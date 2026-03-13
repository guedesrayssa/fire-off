import { NextResponse } from "next/server";
import { registerUser, simulateLatency } from "@/lib/api/mock-db";
import { signAuthToken } from "@/lib/api/jwt";

type RegisterRequestBody = {
  name?: string;
  email?: string;
  password?: string;
  confirmPassword?: string;
};

export async function POST(request: Request) {
  await simulateLatency();

  let body: RegisterRequestBody;

  try {
    body = (await request.json()) as RegisterRequestBody;
  } catch {
    return NextResponse.json({ message: "Payload invalido" }, { status: 400 });
  }

  const name = body.name?.trim() || "";
  const email = body.email?.trim() || "";
  const password = body.password || "";
  const confirmPassword = body.confirmPassword || "";

  if (!name || !email || !password) {
    return NextResponse.json(
      { message: "Nome, email e senha sao obrigatorios" },
      { status: 400 },
    );
  }

  if (confirmPassword && password !== confirmPassword) {
    return NextResponse.json(
      { message: "As senhas nao coincidem" },
      { status: 400 },
    );
  }

  try {
    const user = registerUser({ name, email, password });
    const token = signAuthToken(
      {
        sub: user.id,
        email: user.email,
        name: user.name,
      },
      60 * 60,
    );

    return NextResponse.json(
      {
        token,
        expiresIn: 60 * 60,
        user,
      },
      { status: 201 },
    );
  } catch (error) {
    return NextResponse.json(
      {
        message: error instanceof Error ? error.message : "Nao foi possivel cadastrar usuario",
      },
      { status: 400 },
    );
  }
}
