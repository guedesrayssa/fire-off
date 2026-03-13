import { NextResponse } from "next/server";
import { authenticateUser, simulateLatency } from "@/lib/api/mock-db";
import { signAuthToken } from "@/lib/api/jwt";

type LoginRequestBody = {
  email?: string;
  password?: string;
};

export async function POST(request: Request) {
  await simulateLatency();

  let body: LoginRequestBody;

  try {
    body = (await request.json()) as LoginRequestBody;
  } catch {
    return NextResponse.json({ message: "Payload invalido" }, { status: 400 });
  }

  const email = body.email?.trim() || "";
  const password = body.password || "";

  if (!email || !password) {
    return NextResponse.json(
      { message: "Email e senha sao obrigatorios" },
      { status: 400 },
    );
  }

  try {
    const user = authenticateUser(email, password);
    const token = signAuthToken(
      {
        sub: user.id,
        email: user.email,
        name: user.name,
      },
      60 * 60,
    );

    return NextResponse.json({
      token,
      expiresIn: 60 * 60,
      user,
    });
  } catch (error) {
    return NextResponse.json(
      {
        message:
          error instanceof Error ? error.message : "Nao foi possivel autenticar usuario",
      },
      { status: 401 },
    );
  }
}
