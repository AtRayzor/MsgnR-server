import {Alert, Button, Column, TextField, Typography,} from "@affine-ui/react/components";
import {AuthFormCard} from "@components/accounts/AuthCard";
import {HomeIcon} from "@components/icons/HomeIcon";
import {useSnapshot, useTransform} from "@free-state/react";
import {requestPasswordReset} from "@services/accounts/password-reset";
import {
  type SignInFlowStep,
  signInPageStore,
  submitSignInEmail,
  submitSignInPassword,
} from "@services/accounts/sign-in";
import {type ChangeEventHandler, type SubmitEventHandler, useMemo} from "react";
import {Link, useNavigate} from "react-router";
import "./auth-card.scss";

const EMAIL_REQUIRED_FIELD_ERROR = "Email is required";
const PASSWORD_REQUIRED_FIELD_ERROR = "Password is required";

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

  const handleSubmit: SubmitEventHandler<HTMLFormElement> = (e) => {
    e.preventDefault();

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

  const handleSubmit: SubmitEventHandler<HTMLFormElement> = async (e) => {
    e.preventDefault();

    if (!await submitSignInPassword()) {
      return;
    }

    navigate("/public/auth/sign-in/success");
  };

  const handlePasswordResetRequest = () => {
    requestPasswordReset();
    navigate("/public/password-reset");
  };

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
        <Button size="md" onClick={handlePasswordResetRequest} variant="text">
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
      <Column gap={32} alignItems="center">
        <Column gap={8} alignItems="center">
          <Typography variant="display">Success</Typography>
          <Typography>You have been signed into your account.</Typography>
        </Column>
        <Button to="/" component={Link} icon={<HomeIcon />} variant="tonal">
          Home page
        </Button>
      </Column>
  );
}

function SignInContent({ step }: { step?: SignInFlowStep }) {
  switch (step) {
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

export function SignIn() {
  const state = useSnapshot(signInPageStore);

  return (
    <Column gap={24}>
      {state.notification && (
        <Alert
          title={state.notification.title}
          color={state.notification.severity}
          variant="tonal"
        >
          {state.notification.message}
        </Alert>
      )}
      <SignInContent step={state.currentStep} />
    </Column>
  );
}
