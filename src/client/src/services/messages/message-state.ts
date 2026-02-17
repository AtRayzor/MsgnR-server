import {createStore} from "free-state";

export type InputMessageTarget = "user" | "conversation" | "none";

export type InputMessageStatus = "empty" | "created" | "edited" | "sent";

interface NewMessageStateBase {
    status: InputMessageStatus;
    target: InputMessageTarget;
    senderId?: string;
    text?: string;
    sentAt?: number;
    editedAt?: number;
}

export interface EmptyInputMessageState extends NewMessageStateBase{
    status: "empty";
    target: "none";
    senderId?: undefined;
    text?: undefined;
    sentAt?: undefined;
    editedAt?: undefined;
}

export interface TargetedInputMessageState extends NewMessageStateBase {
    status: Exclude<InputMessageStatus, "empty">;
    target: "user";
    targetUserId?: string;
}

export interface ConversationInputMessageState extends NewMessageStateBase {
    status: Exclude<InputMessageStatus, "empty">;
    target: "conversation";
    conversationId: string;
}


export type InputMessageState = EmptyInputMessageState | TargetedInputMessageState  | ConversationInputMessageState;

export const inputMessageStore= createStore<InputMessageState>({status: "empty", target: "none"});