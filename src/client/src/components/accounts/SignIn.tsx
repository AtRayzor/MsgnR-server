import { AuthFormCard } from "@components/accounts/AuthCard.tsx";
import {
  Button,
  Column,
  TextField,
  Typography,
} from "@affine-ui/react/components";
import { useSnapshot, useTransform } from "@free-state/react";
import {
  signInPageStore,
  submitSignInEmail,
  submitSignInPassword,
} from "@services/accounts/sign-in.ts";
import { type ChangeEventHandler, type FormEventHandler, useMemo } from "react";
import { Link, useNavigate } from "react-router";

const EMAIL_REQUIRED_FIELD_ERROR = "Email is required";
const PASSWORD_REQUIRED_FIELD_ERROR = "Password is required";
import "./auth-card.scss";
import {requestPasswordReset} from "@services/accounts/password-reset.ts";

function SignInIdentityStep() {
  const [state, transform] = useTransform(signInPageStore);
  const navigate = useNavigate();
  const emailErrorField = useMemo(() => {
    return (
      state.emailFieldError ||
      (!state.email && EMAIL_REQUIRED_FIELD_ERROR) ||
      undefined
    );
  }, [state.email, state.emailFieldError]);

  const handleChange: ChangeEventHandler<HTMLInputElement> = (e) => {
    const email = e.target?.value;
    const emailFieldError = !email ? EMAIL_REQUIRED_FIELD_ERROR : undefined;
    transform((current) => ({ ...current, email, emailFieldError }));
  };

  const handleSubmit: FormEventHandler<HTMLFormElement> = () => {
    if (!submitSignInEmail()) {
      return;
    }

    navigate("/public/auth/sign-in/password");
  };

  return (
    <AuthFormCard
      title="User Identity"
      headerSupportText="Enter your email address."
      actions={
        <>
          <Button variant="text">Register</Button>
          <Button type="submit">Continue</Button>
        </>
      }
      onSubmit={handleSubmit}
    >
      <TextField
        className="input-field"
        label="Email"
        type="email"
        variant="outlined"
        onChange={handleChange}
        value={state.email}
        error={Boolean(emailErrorField)}
        errorText={emailErrorField}
      />
    </AuthFormCard>
  );
}

function SignInPasswordStep() {
  const [state, transform] = useTransform(signInPageStore);
  const navigate = useNavigate();

  const passwordErrorField = useMemo(() => {
    return (
      state.passwordFieldError ||
      (!state.password && PASSWORD_REQUIRED_FIELD_ERROR) ||
      undefined
    );
  }, [state.password, state.passwordFieldError]);

  const handleChange: ChangeEventHandler<HTMLInputElement> = (e) => {
    const password = e.target?.value;
    const passwordFieldError = !password
      ? PASSWORD_REQUIRED_FIELD_ERROR
      : undefined;
    transform((current) => ({ ...current, password, passwordFieldError }));
  };

  const handleSubmit: FormEventHandler<HTMLFormElement> = () => {
    if (!submitSignInPassword()) {
      return;
    }

    navigate("/public/auth/sign-in/success");
  };

  const handlePasswordResetRequest = () =>{
    requestPasswordReset();
    navigate("/public/password-reset")
  }

  return (
    <AuthFormCard
      title="Password"
      headerSupportText="Password."
      actions={
        <>
          <Button type="submit">Sign in</Button>
        </>
      }
      onSubmit={handleSubmit}
      authActions={
        <Button size="md" onClick={} variant="text">
          Forgot your password?
        </Button>
      }
    >
      <TextField
        className="input-field"
        variant="outlined"
        label="Passowrd"
        type="password"
        required
        onChange={handleChange}
        value={state.password}
        error={Boolean(passwordErrorField)}
        errorText={passwordErrorField}
      />
    </AuthFormCard>
  );
}

function SignInSuccessNotificationStep() {
  return (
    <Column gap={8}>
      <Typography variant="display">Success</Typography>
      <Typography>You have been signed into your account.</Typography>
    </Column>
  );
}

export function SignIn() {
  const state = useSnapshot(signInPageStore);

  switch (state.currentStep) {
    case "identity": {
      return <SignInIdentityStep />;
    }
    case "password": {
      return <SignInPasswordStep />;
    }
    case "success": {
      return <SignInSuccessNotificationStep />;
    }
    default:
      return null;
  }
}
