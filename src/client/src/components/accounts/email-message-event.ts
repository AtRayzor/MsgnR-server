
export enum AccountEmailMessageKind {
    VERIFICATION = "Verification",
    PASSWORD_RESET = "PasswordReset",
}

interface MessageEventBase {
    successful: boolean;
    kind: AccountEmailMessageKind
}

export interface EmailMessageSuccessEvent extends MessageEventBase{
    successful: true;
}

export interface EmailMessageFailureEvent extends MessageEventBase{
    successful: false;
}

export  type EmailMessageEvent = EmailMessageSuccessEvent | EmailMessageFailureEvent;