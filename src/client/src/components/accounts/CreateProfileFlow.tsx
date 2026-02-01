import {
  Button,
  Column,
  TextField,
  Typography,
} from "@affine-ui/react/components";
import { AuthCard } from "@components/accounts/AuthCard";
import { useSnapshot, useTransform } from "@free-state/react";
import {
  createProfileFlowPageStore,
  submitUserInfo,
} from "@services/accounts/create-profile-flow";
import {type ChangeEventHandler, type SubmitEventHandler, useMemo} from "react";
import { useNavigate } from "react-router";

const createRequiredError = (field: string) => `${field} is required.`;

const nameInvalidError = "Only letters characters are allowed";
const nameRegex = /^[a-zA-Z]+$/;
const displayNameRegex = /^\w/;
const birthdateRestrictionRegext = /^(?:\d{1,2}|(?:\d{1,2}\/){1,2}\d{0,4})$/;
const birthdateRegex =
  /^(?:02\/(?:0[1-9]|[1-2]\d)|(?:04|06|09|11)\/(?:0[1-9]|[1-2]\d|30)|(?:01|03|05|07|08|10|12)\/(?:0[1-9]|[1-2]\d|3[0-1]))\/(?:19|20)\d\d/;

export function BasicUserInformationStep() {
  const [state, transform] = useTransform(createProfileFlowPageStore);
  const navigate = useNavigate();
  const {
    givenNameFieldError,
    familyNameFieldError,
    displayNameFieldError,
    birthdateFieldError,
    phoneNumberFieldError,
  } = useMemo(() => {
    return {
      givenNameFieldError:
        state.givenNameFieldError ||
        (!state.givenName && createRequiredError("First name")) ||
        undefined,
      familyNameFieldError:
        state.familyNameFieldError ||
        (!state.familyName && createRequiredError("Last name")) ||
        undefined,
      birthdateFieldError:
        state.birthdateFieldError ||
        (!state.birthdate && createRequiredError("Birthdate")) ||
        undefined,
      displayNameFieldError:
        state.displayNameFieldError ||
        (!state.displayName && createRequiredError("Display name")) ||
        undefined,
      phoneNumberFieldError: state.phoneNumberFieldError,
    };
  }, [
    state.birthdate,
    state.birthdateFieldError,
    state.displayName,
    state.displayNameFieldError,
    state.familyName,
    state.familyNameFieldError,
    state.givenName,
    state.givenNameFieldError,
    state.phoneNumberFieldError,
  ]);

  const handleGivenNameChanged: ChangeEventHandler<HTMLInputElement> = (e) => {
    const value = e.target?.value;
    const givenNameFieldError = !value
      ? createRequiredError("First name")
      : undefined;
    const givenName =
      !value || (!givenNameFieldError && nameRegex.test(value))
        ? value
        : state.givenName;

    transform((current) => ({
      ...current,
      givenName,
      givenNameFieldError,
    }));
  };

  const handleFamilyNameChanged: ChangeEventHandler<HTMLInputElement> = (e) => {
    const value = e.target?.value;
    const familyNameFieldError = !value
      ? createRequiredError("First name")
      : undefined;
    const familyName =
      !value || (!familyNameFieldError && nameRegex.test(value))
        ? value
        : state.familyName;

    transform((current) => ({
      ...current,
      familyName,
      familyNameFieldError,
    }));
  };

  const handleDisplayNameChange: ChangeEventHandler<HTMLInputElement> = (e) => {
    const value = e.target?.value;

    transform((current) => {
      if (!value) {
        return {
          ...current,
          displayName: value,
          displayNameFieldError: "Display name is required.",
        };
      }

      const displayName = displayNameRegex.test(value)
        ? value
        : current.displayName;

      return {
        ...current,
        displayName,
        displayNameFieldError: undefined,
      };
    });
  };

  const handlePhoneNumberChange: ChangeEventHandler<HTMLInputElement> = (e) => {
    const value = e.target?.value;

    transform((current) => ({
      ...current,
      phoneNumber: { number: value, type: "cellular" },
    }));
  };

  const handleBirthdateChange: ChangeEventHandler<HTMLInputElement> = (e) => {
    const value = e.target?.value;

    transform((current) => {
      if (!value) {
        return {
          ...current,
          birthdate: value,
          birthdateFieldError: "Enter a birthday with format mm/dd/yyyy.",
        };
      }

      const birthdateFieldError = !birthdateRegex.test(value)
        ? "Invalid format. Should be mm/dd/yyyy."
        : undefined;

      const birthdate = birthdateRestrictionRegext.test(value)
        ? value
        : state.birthdate;

      return {
        ...current,
        birthdate,
        birthdateFieldError,
      };
    });
  };

  const onSubmit: SubmitEventHandler<HTMLFormElement> = (e) => {
    e?.preventDefault();

    if (!submitUserInfo()) {
      return;
    }
    navigate("/account/profile/new/success");
  };

  return (
    <AuthCard
      title="Profile Info"
      headerSupportText="Inter your name, age, and phone number (optional). "
      actionsTrailing={
        <>
          <Button onClick={onSubmit}>Continue</Button>
        </>
      }
    >
      <Column component="form" gap={24}>
        <TextField
          className="input-field"
          label="First name"
          type="text"
          variant="outlined"
          value={state.givenName}
          onChange={handleGivenNameChanged}
          error={Boolean(givenNameFieldError)}
          errorText={givenNameFieldError}
        />
        <TextField
          className="input-field"
          label="Last name"
          type="text"
          variant="outlined"
          required
          value={state.familyName}
          onChange={handleFamilyNameChanged}
          error={Boolean(familyNameFieldError)}
          errorText={familyNameFieldError}
        />
        <TextField
          className="input-field"
          type="text"
          variant="outlined"
          required
          value={state.displayName}
          onChange={handleDisplayNameChange}
          error={Boolean(displayNameFieldError)}
          errorText={displayNameFieldError}
        ></TextField>
        <TextField
          className="input-field"
          label="Phone number"
          type="text"
          variant="outlined"
          required
          value={state.phoneNumber?.number}
          onChange={handlePhoneNumberChange}
          error={Boolean(phoneNumberFieldError)}
          errorText={phoneNumberFieldError}
        />
        <TextField
          className="input-field"
          label="Birthdate"
          type="text"
          variant="outlined"
          required
          value={state.birthdate}
          onChange={handleBirthdateChange}
          error={Boolean(phoneNumberFieldError)}
          errorText={birthdateFieldError}
          supportingText="mm/dd/yyyy"
        />
      </Column>
    </AuthCard>
  );
}

export function CreateProfileSuccess() {
  return (
    <Column gap={8}>
      <Typography variant="display">Success</Typography>
      <Typography>Your profile has been created.</Typography>
    </Column>
  );
}

export function CreateProfileFlow() {
  const state = useSnapshot(createProfileFlowPageStore);

  switch (state.step) {
    case "info": {
      return <BasicUserInformationStep />;
    }
    case "success": {
      return <CreateProfileSuccess />;
    }
    default: {
      return null;
    }
  }
}
