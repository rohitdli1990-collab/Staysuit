
import { createRemoteJWKSet, jwtVerify, importPKCS8, SignJWT } from "npm:jose@5.9.6";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
};

const jsonResponse = (data: unknown, status = 200) =>
  new Response(JSON.stringify(data), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });

const firebaseKeys = createRemoteJWKSet(
  new URL("https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com")
);

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  if (req.method !== "POST") {
    return jsonResponse({ error: "Method not allowed" }, 405);
  }

  try {
    // 1. Verify Firebase ID token
    const authorization = req.headers.get("Authorization") ?? "";
    const match = authorization.match(/^Bearer (.+)$/);

    if (!match) {
      return jsonResponse({ error: "Missing Firebase token" }, 401);
    }

    const projectId = Deno.env.get("FIREBASE_PROJECT_ID");
    const serviceAccountJson = Deno.env.get("FIREBASE_SERVICE_ACCOUNT_JSON");

    if (!projectId || !serviceAccountJson) {
      throw new Error("Server credentials not configured");
    }

    const { payload } = await jwtVerify(match[1], firebaseKeys, {
      issuer: `https://securetoken.google.com/${projectId}`,
      audience: projectId,
    });

    const uid = payload.sub;
    const email = payload.email;

    if (!uid || !email) {
      return jsonResponse({ error: "Invalid Firebase user" }, 401);
    }

    // 2. Validate request
    const body = await req.json();
    const companyName = String(body.companyName ?? "").trim();
    const contactName = String(body.contactName ?? "").trim();
    const phone = String(body.phone ?? "").trim();

    if (
      companyName.length < 2 || companyName.length > 100 ||
      contactName.length < 2 || contactName.length > 100 ||
      !/^[0-9+()\-\s]{7,20}$/.test(phone)
    ) {
      return jsonResponse({ error: "Invalid company registration details" }, 400);
    }

    // 3. Create Google OAuth access token
    const serviceAccount = JSON.parse(serviceAccountJson);

    if (serviceAccount.project_id !== projectId) {
      throw new Error("Firebase project mismatch");
    }

    const privateKey = await importPKCS8(
      serviceAccount.private_key,
      "RS256"
    );

    const assertion = await new SignJWT({
      scope: "https://www.googleapis.com/auth/datastore",
    })
      .setProtectedHeader({ alg: "RS256", typ: "JWT" })
      .setIssuer(serviceAccount.client_email)
      .setSubject(serviceAccount.client_email)
      .setAudience(serviceAccount.token_uri)
      .setIssuedAt()
      .setExpirationTime("1h")
      .sign(privateKey);

    const tokenResponse = await fetch(serviceAccount.token_uri, {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: new URLSearchParams({
        grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
        assertion,
      }),
    });

    if (!tokenResponse.ok) {
      throw new Error("Google access token request failed");
    }

    const { access_token } = await tokenResponse.json();

    // 4. Firestore REST configuration
    const baseUrl =
      `https://firestore.googleapis.com/v1/projects/${projectId}/databases/(default)/documents`;

    const headers = {
      Authorization: `Bearer ${access_token}`,
      "Content-Type": "application/json",
    };

    const userUrl = `${baseUrl}/users/${uid}`;

    // 5. Read existing user profile
    const userResponse = await fetch(userUrl, { headers });

    if (userResponse.status === 404) {
      return jsonResponse({ error: "User profile not found. Please sign in again." }, 404);
    }

    if (!userResponse.ok) {
      throw new Error("Unable to read user profile");
    }

    const userDocument = await userResponse.json();

    if (userDocument.fields?.companyId?.stringValue) {
      return jsonResponse({ error: "This account already belongs to a company" }, 409);
    }

    const fullName = contactName;
    const companyId = crypto.randomUUID();

    const encode = (value: string) => ({ stringValue: value });
    const timestamp = { timestampValue: new Date().toISOString() };

    // 6. Prepare company document
    const companyDoc = {
      fields: {
        companyName: encode(companyName),
        contactName: encode(contactName),
        phone: encode(phone),
        email: encode(email),
        createdBy: encode(uid),
        status: encode("ACTIVE"),
        createdAt: timestamp,
      },
    };

    // 7. Prepare membership document
    const membershipDoc = {
      fields: {
        role: encode("COMPANY_ADMIN"),
        status: encode("ACTIVE"),
        hotelIds: { arrayValue: { values: [] } },
        createdAt: timestamp,
      },
    };

    // 8. Create company, membership and update user profile
    const commitResponse = await fetch(
      `${baseUrl}:commit`,
      {
        method: "POST",
        headers,
        body: JSON.stringify({
          writes: [
            {
              update: {
                name: `${baseUrl}/companies/${companyId}`,
                ...companyDoc,
              },
              currentDocument: { exists: false },
            },
            {
              update: {
                name: `${baseUrl}/companies/${companyId}/memberships/${uid}`,
                ...membershipDoc,
              },
              currentDocument: { exists: false },
            },
            {
              update: {
                name: userDocument.name,
                fields: {
                  fullName: encode(fullName),
                  accountStatus: encode("ACTIVE"),
                  companyId: encode(companyId),
                },
              },
              updateMask: {
                fieldPaths: ["fullName", "accountStatus", "companyId"],
              },
              currentDocument: {
                updateTime: userDocument.updateTime,
              },
            },
          ],
        }),
      }
    );

    if (!commitResponse.ok) {
      const errorText = await commitResponse.text();
      console.error("Firestore commit failed:", errorText);
      throw new Error("Company creation failed");
    }

    return jsonResponse({
      success: true,
      companyId,
      role: "COMPANY_ADMIN",
    });

  } catch (error) {
    console.error("create-company error:", error);
    return jsonResponse({ error: "Internal server error" }, 500);
  }
});
