import {Alert, Button, Column, Row, TextField, Typography,} from "@affine-ui/react/components";
import {AuthFormCard} from "@components/accounts/AuthCard";
import type {EmailMessageEvent} from "@components/accounts/email-message-event";
import {CheckCircleIcon} from "@components/icons/CheckCircleIcon";
import {XCircleIcon} from "@components/icons/XCircleIcon";
import {useSnapshot, useTransform} from "@free-state/react";
import {useServerEvents} from "@infrastructure/server-event-hook";
import {
  type PasswordFieldValidationState,
  passwordIsValid,
  type RegistrationPageStep,
  registrationPageStore,
  submitEmail,
  submitPassword,
} from "@services/accounts/register";
import {createSignInRoute} from "@services/accounts/sign-in";
import {type ChangeEventHandler, type SubmitEventHandler, useMemo,} from "react";
import {Link, useNavigate} from "react-router";

const passwordHasUppercaseRegex = /^((?=.*[A-Z])).+$/;
const passwordHasLowercaseRegex = /^((?=.*[a-z])).+$/;
const passwordHasDigitRegex = /^((?=.*[0-9])).+/;
const passwordHasSpecialCharRegex = /^((?=.*[^\w\s])).+$/;
const passwordInvalidCharsRegex = /^((?=.*\s)).+$/;
const passwordLengthRegex = /^.{8,25}$/;

const emailValidationRegex =
  /^(?<local>[\w!#$%&'*+/=?^_`{|}~\-.]+|""""[^"]+"""")(?<!.{64})@(?<domain>[\w-]+\.[A-Za-z]{2,}|(?:0|1\d{0,2}|2[0-4]\d|25[0-5])(?:.(?:0|1\d{0,2}|2[0-4]\d|25[0,5])){3}(?::\d)?)(?<!.{255})(?<!.{320})$/;

export function CredentialsStep() {
  const navigate = useNavigate();
  const [state, transform] = useTransform(registrationPageStore);

  const fieldError = useMemo(() => {
    if (state.emailFieldError) {
      return state.emailFieldError;
    }
    if (!state.email) {
      return "Email is required";
    }
    return undefined;
  }, [state]);

  const handleChange: ChangeEventHandler<HTMLInputElement> = (e) => {
    const value = e.target.value;

    transform((current) => {
      if (!value) {
        return {
          ...current,
          email: value,
          emailFieldError: "Email is required",
        };
      }

      if (!emailValidationRegex.test(value)) {
        return { ...current, email: value, emailFieldError: "Invalid email" };
      }

      return { ...current, email: value, emailFieldError: undefined };
    });
  };

  const handleSubmit: SubmitEventHandler<HTMLFormElement> = async (e) => {
    e.preventDefault();

    if (!(await submitEmail())) {
      return;
    }

    navigate("/public/auth/register/password");
  };

  return (
    <AuthFormCard
      title="User Identity"
      headerSupportText="Please enter your email address."
      actions={
        <Button
          type="submit"
          wrapperClassName="submit-button-wrapper"
          disabled={Boolean(fieldError)}
        >
          Continue
        </Button>
      }
      onSubmit={handleSubmit}
    >
      <TextField
        label="Email"
        type="email"
        value={state.email}
        onChange={handleChange}
        variant="outlined"
        className="input-field"
        error={Boolean(fieldError)}
        errorText={fieldError}
      />
    </AuthFormCard>
  );
}

function PasswordValidationItem({
  label,
  isValid,
}: {
  label: string;
  isValid?: boolean;
}) {
  const Icon = isValid ? CheckCircleIcon : XCircleIcon;
  const colorValue = isValid ? "success" : "error";
  const colorClassName = "validation-item " + colorValue;

  return (
    <Row gap={6} className={colorClassName} alignItems="center">
      <Icon />
      <Typography variant="label" size="lg" color={colorValue}>
        {label}
      </Typography>
    </Row>
  );
}

function hasPasswordFieldError(
  password: string | undefined,
  state: PasswordFieldValidationState | undefined,
) {
  return Boolean(
    !password ||
    !state ||
    !state.hasUppercase ||
    !state.hasLowercase ||
    !state.hasDigit ||
    !state.hasSpecial ||
    !state.hasValidLength ||
    state.hasInvalidChars,
  );
}
function PasswordValidation() {
  const { passwordFieldValidation: validation } = useSnapshot(
    registrationPageStore,
  );
  const {
    hasUppercase,
    hasLowercase,
    hasDigit,
    hasSpecial,
    hasValidLength,
    passwordsMatch,
  } = validation ?? {};

  return (
    <Column gap={10}>
      <PasswordValidationItem
        label="one or more upercase letters"
        isValid={hasUppercase}
      />
      <PasswordValidationItem
        label="one or more lowercase letters"
        isValid={hasLowercase}
      />
      <PasswordValidationItem label="one or more digits" isValid={hasDigit} />
      <PasswordValidationItem
        label="one or more special characters"
        isValid={hasSpecial}
      />
      <PasswordValidationItem
        label="8 - 25 characters long"
        isValid={hasValidLength}
      />
      <PasswordValidationItem
        label="passwords match"
        isValid={passwordsMatch}
      />
    </Column>
  );
}

function PasswordStep() {
  const navigate = useNavigate();
  const [state, transform] = useTransform(registrationPageStore);
  const hasFieldError = hasPasswordFieldError(
    state.password,
    state.passwordFieldValidation,
  );
  const hasRepeatPasswordFieldError = Boolean(
    state.password && state.repeatPassword !== state.password,
  );
  const handlePasswordChange: ChangeEventHandler<HTMLInputElement> = (e) => {
    const value = e.target.value;
    transform((current) => {
      if (!value) {
        return {
          ...current,
          password: undefined,
          passwordFieldValidation: undefined,
        };
      }

      const passwordFieldValidation: PasswordFieldValidationState = {
        hasUppercase: passwordHasUppercaseRegex.test(value),
        hasLowercase: passwordHasLowercaseRegex.test(value),
        hasDigit: passwordHasDigitRegex.test(value),
        hasSpecial: passwordHasSpecialCharRegex.test(value),
        hasValidLength: passwordLengthRegex.test(value),
        hasInvalidChars: passwordInvalidCharsRegex.test(value),
      };

      return {
        ...current,
        password: value,
        passwordFieldValidation,
      };
    });
  };

  const handleRepeatPasswordChange: ChangeEventHandler<HTMLInputElement> = (
    e,
  ) => {
    const value = e.target?.value;
    const passwordsMatch = Boolean(
      (value || state.password) && value === state.password,
    );

    transform((current) => ({
      ...current,
      repeatPassword: value,
      passwordFieldValidation: {
        ...state.passwordFieldValidation,
        passwordsMatch,
      },
    }));
  };

  const handleSubmit: SubmitEventHandler<HTMLFormElement> = async (e) => {
    e.preventDefault();
    if (!passwordIsValid() || !(await submitPassword())) {
      return;
    }

    navigate("/public/auth/register/verification");
  };

  return (
    <AuthFormCard
      title="Password"
      headerSupportText="Please enter your password or click the link to reset your password."
      onSubmit={handleSubmit}
      actions={
        <Button
          type="submit"
          wrapperClassName="submit-button-wrapper"
          disabled={hasFieldError || hasRepeatPasswordFieldError}
        >
          Submit
        </Button>
      }
    >
      <Column wrapperClassName="form-wrapper" gap={16}>
        <Column gap={16}>
          <TextField
            label="Password"
            type="password"
            value={state.password}
            required
            onChange={handlePasswordChange}
            variant="outlined"
            className="input-field"
            error={hasFieldError}
            key="password"
          />
          <TextField
            label="Repeat your password"
            type="password"
            required
            value={state.repeatPassword}
            onChange={handleRepeatPasswordChange}
            variant="outlined"
            className="input-field"
            error={hasRepeatPasswordFieldError}
            key="retype"
          />
        </Column>
        <PasswordValidation />
      </Column>
    </AuthFormCard>
  );
}

function VerificationStep() {
  const navigate = useNavigate();

  useServerEvents<EmailMessageEvent>("/accounts/messages/events", {
    onEvent(event) {
      if (!event.successful || event.kind !== "Verification" || !navigate) {
        return;
      }
      navigate("/public/auth/register/complete");
    },
  });

  return (
    <Column gap={8}>
      <Typography variant="display" size="lg">
        Account Verification
      </Typography>
      <Typography variant="body" color="onSurfaceVariant">
        A confirmation email has been sent to address you provided.
      </Typography>
      <Button type="submit" variant="text">
        Resend email
      </Button>
    </Column>
  );
}

function RegisterSuccessStep() {
  return (
    <Column gap={32}>
      <Column gap={8}>
        <Typography variant="display">Success</Typography>
        <Typography>Your account has been created.</Typography>
      </Column>
      <Row gap={4}>
        <Button to="/" component={Link} variant="text">Home page</Button>
        <Button to={createSignInRoute('identity')} component={Link} variant="tonal">
          Sign in now
        </Button>
      </Row>
    </Column>
  );
}

export function RegistrationContent({ step }: { step: RegistrationPageStep }) {
  return (
    <>
      {step === "identity" && <CredentialsStep />}
      {step === "password" && <PasswordStep />}
      {step === "verification" && <VerificationStep />}

      {step === "complete" && <RegisterSuccessStep />}
    </>
  );
}

export function Register() {
  const state = useSnapshot(registrationPageStore);
  if (!state.step) {
    return null;
  }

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
      <RegistrationContent step={state.step} />
    </Column>
  );
}
