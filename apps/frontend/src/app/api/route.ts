import { NextResponse } from "next/server";
import { authMockCredentials } from "@/lib/api/mock-db";

export async function GET() {
  return NextResponse.json({
    message: "Mock API FireOff online",
    endpoints: [
      "/api/auth/login",
      "/api/auth/register",
      "/api/auth/me",
      "/api/resources",
      "/api/occurrences",
      "/api/bases",
      "/api/statistics",
    ],
    authMockCredentials,
  });
}
