'use client';

import { useState, useEffect, useCallback } from 'react';
import { AccountFieldCard } from './account-field-card';
import { getMe, updateProfile, updateEmail, updatePassword, type User } from '@/services/auth';

export function AccountSettingsPage() {
  const [user, setUser] = useState<User | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');

  const [isSavingName, setIsSavingName] = useState(false);
  const [isSavingEmail, setIsSavingEmail] = useState(false);
  const [isSavingPassword, setIsSavingPassword] = useState(false);

  const [nameSuccess, setNameSuccess] = useState(false);
  const [emailSuccess, setEmailSuccess] = useState(false);
  const [passwordSuccess, setPasswordSuccess] = useState(false);

  const [nameError, setNameError] = useState<string | null>(null);
  const [emailError, setEmailError] = useState<string | null>(null);
  const [passwordError, setPasswordError] = useState<string | null>(null);

  useEffect(() => {
    async function fetchUser() {
      try {
        const userData = await getMe();
        setUser(userData);
        setName(userData.name);
        setEmail(userData.email);
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Erro ao carregar dados');
      } finally {
        setIsLoading(false);
      }
    }
    fetchUser();
  }, []);

  const handleSaveName = useCallback(async () => {
    if (!name.trim()) {
      setNameError('Nome é obrigatório');
      return;
    }
    setIsSavingName(true);
    setNameError(null);
    setNameSuccess(false);
    try {
      const updated = await updateProfile(name);
      setUser(updated);
      setNameSuccess(true);
      setTimeout(() => setNameSuccess(false), 3000);
    } catch (err) {
      setNameError(err instanceof Error ? err.message : 'Erro ao atualizar nome');
    } finally {
      setIsSavingName(false);
    }
  }, [name]);

  const handleSaveEmail = useCallback(async () => {
    if (!email.trim()) {
      setEmailError('Email é obrigatório');
      return;
    }
    setIsSavingEmail(true);
    setEmailError(null);
    setEmailSuccess(false);
    try {
      const updated = await updateEmail(email);
      setUser(updated);
      setEmailSuccess(true);
      setTimeout(() => setEmailSuccess(false), 3000);
    } catch (err) {
      setEmailError(err instanceof Error ? err.message : 'Erro ao atualizar email');
    } finally {
      setIsSavingEmail(false);
    }
  }, [email]);

  const handleSavePassword = useCallback(async () => {
    if (!currentPassword || !newPassword) {
      setPasswordError('Preencha todos os campos de senha');
      return;
    }
    if (newPassword !== confirmPassword) {
      setPasswordError('As senhas não coincidem');
      return;
    }
    if (newPassword.length < 8) {
      setPasswordError('A nova senha deve ter no mínimo 8 caracteres');
      return;
    }
    setIsSavingPassword(true);
    setPasswordError(null);
    setPasswordSuccess(false);
    try {
      await updatePassword(currentPassword, newPassword);
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
      setPasswordSuccess(true);
      setTimeout(() => setPasswordSuccess(false), 3000);
    } catch (err) {
      setPasswordError(err instanceof Error ? err.message : 'Erro ao atualizar senha');
    } finally {
      setIsSavingPassword(false);
    }
  }, [currentPassword, newPassword, confirmPassword]);

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-[var(--color-light)]/70">Carregando...</div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-red-400">{error}</div>
      </div>
    );
  }

  return (
    <div className="flex flex-col gap-8 max-w-4xl">
      <header>
        <h1 className="text-xl font-semibold text-[var(--color-light)] mb-2">
          Dados da conta
        </h1>
        <p className="text-sm text-[var(--color-light)]/85 max-w-2xl leading-relaxed">
          Gerencie suas informações pessoais e credenciais de acesso.
        </p>
      </header>

      <AccountFieldCard
        title="Nome"
        description="Este nome será exibido no sistema."
      >
        <div className="flex flex-col gap-4">
          <input
            type="text"
            value={name}
            onChange={(e) => setName(e.target.value)}
            className="w-full bg-[var(--color-dark-primary)] border border-[var(--color-gray)]/30 rounded-lg py-3 px-4 text-sm text-[var(--color-light)] placeholder-[var(--color-gray)] focus:outline-none focus:ring-2 focus:ring-[var(--color-teal)]"
            placeholder="Seu nome"
          />
          {nameError && <p className="text-sm text-red-400">{nameError}</p>}
          {nameSuccess && <p className="text-sm text-green-400">Nome atualizado com sucesso!</p>}
          <div className="flex justify-end">
            <button
              type="button"
              onClick={handleSaveName}
              disabled={isSavingName}
              className="flex items-center gap-2 px-5 py-3 rounded-lg text-sm font-medium min-h-[44px] bg-[var(--color-green-accent)] text-[var(--color-dark-primary)] hover:bg-[var(--color-green-accent)]/90 disabled:opacity-70 disabled:cursor-not-allowed transition-colors duration-200"
            >
              {isSavingName ? 'Salvando...' : 'Salvar nome'}
            </button>
          </div>
        </div>
      </AccountFieldCard>

      <AccountFieldCard
        title="Email"
        description="Seu email de acesso ao sistema."
      >
        <div className="flex flex-col gap-4">
          <input
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            className="w-full bg-[var(--color-dark-primary)] border border-[var(--color-gray)]/30 rounded-lg py-3 px-4 text-sm text-[var(--color-light)] placeholder-[var(--color-gray)] focus:outline-none focus:ring-2 focus:ring-[var(--color-teal)]"
            placeholder="seu@email.com"
          />
          {emailError && <p className="text-sm text-red-400">{emailError}</p>}
          {emailSuccess && <p className="text-sm text-green-400">Email atualizado com sucesso!</p>}
          <div className="flex justify-end">
            <button
              type="button"
              onClick={handleSaveEmail}
              disabled={isSavingEmail}
              className="flex items-center gap-2 px-5 py-3 rounded-lg text-sm font-medium min-h-[44px] bg-[var(--color-green-accent)] text-[var(--color-dark-primary)] hover:bg-[var(--color-green-accent)]/90 disabled:opacity-70 disabled:cursor-not-allowed transition-colors duration-200"
            >
              {isSavingEmail ? 'Salvando...' : 'Salvar email'}
            </button>
          </div>
        </div>
      </AccountFieldCard>

      <AccountFieldCard
        title="Senha"
        description="Altere sua senha de acesso. A nova senha deve ter no mínimo 8 caracteres."
      >
        <div className="flex flex-col gap-4">
          <input
            type="password"
            value={currentPassword}
            onChange={(e) => setCurrentPassword(e.target.value)}
            className="w-full bg-[var(--color-dark-primary)] border border-[var(--color-gray)]/30 rounded-lg py-3 px-4 text-sm text-[var(--color-light)] placeholder-[var(--color-gray)] focus:outline-none focus:ring-2 focus:ring-[var(--color-teal)]"
            placeholder="Senha atual"
          />
          <input
            type="password"
            value={newPassword}
            onChange={(e) => setNewPassword(e.target.value)}
            className="w-full bg-[var(--color-dark-primary)] border border-[var(--color-gray)]/30 rounded-lg py-3 px-4 text-sm text-[var(--color-light)] placeholder-[var(--color-gray)] focus:outline-none focus:ring-2 focus:ring-[var(--color-teal)]"
            placeholder="Nova senha"
          />
          <input
            type="password"
            value={confirmPassword}
            onChange={(e) => setConfirmPassword(e.target.value)}
            className="w-full bg-[var(--color-dark-primary)] border border-[var(--color-gray)]/30 rounded-lg py-3 px-4 text-sm text-[var(--color-light)] placeholder-[var(--color-gray)] focus:outline-none focus:ring-2 focus:ring-[var(--color-teal)]"
            placeholder="Confirmar nova senha"
          />
          {passwordError && <p className="text-sm text-red-400">{passwordError}</p>}
          {passwordSuccess && <p className="text-sm text-green-400">Senha atualizada com sucesso!</p>}
          <div className="flex justify-end">
            <button
              type="button"
              onClick={handleSavePassword}
              disabled={isSavingPassword}
              className="flex items-center gap-2 px-5 py-3 rounded-lg text-sm font-medium min-h-[44px] bg-[var(--color-green-accent)] text-[var(--color-dark-primary)] hover:bg-[var(--color-green-accent)]/90 disabled:opacity-70 disabled:cursor-not-allowed transition-colors duration-200"
            >
              {isSavingPassword ? 'Salvando...' : 'Alterar senha'}
            </button>
          </div>
        </div>
      </AccountFieldCard>
    </div>
  );
}
