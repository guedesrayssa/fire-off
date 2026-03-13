import { NextResponse } from "next/server";
import { findUserById } from "@/lib/api/mock-db";
import { verifyAuthToken } from "@/lib/api/jwt";

function extractBearerToken(authorizationHeader: string | null): string | null {
  if (!authorizationHeader) {
    return null;
  }

  const [scheme, token] = authorizationHeader.split(" ");

  if (scheme !== "Bearer" || !token) {
    return null;
  }

  return token;
}

export async function GET(request: Request) {
  const token = extractBearerToken(request.headers.get("authorization"));

  if (!token) {
    return NextResponse.json({ message: "Token ausente" }, { status: 401 });
  }

  const payload = verifyAuthToken(token);

  if (!payload) {
    return NextResponse.json({ message: "Token invalido ou expirado" }, { status: 401 });
  }

  const user = findUserById(payload.sub);

  if (!user) {
    return NextResponse.json({ message: "Usuario nao encontrado" }, { status: 404 });
  }

  return NextResponse.json({ user });
}
