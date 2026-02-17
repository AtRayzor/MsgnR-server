export type RegistrationStage = "Identity" | "Password";
export type SigninStage = "Identity" | "Password";
export enum AccountStatus  {
    CREATED = 'Created',
    ACTIVE = "Active",
    SUSPENDED = 'Suspended'
}

export enum EmailStatus {
    UNVERIFIED = 'Unverified',
    VERIFIED = "Verified",
    MODIFIED = "Modified"
}

export interface RegistrationEndpointModel {
 stage: RegistrationStage;
 email?: string;
 password?: string;
 repeatedPassword?: string;
}

export interface SignInEndpointRequestModel {
    stage: SigninStage;
    email?: string;
    password?: string;
}

export interface SignInEndpointResponseModel {
    email?: string;
    accessToken?: string;
    status: AccountStatus;
    emailStatus: EmailStatus;
    displayName?: string;
}


export interface CreateProfileEndpointRequestModel {
    givenName: string;
    familyName: string;
    displayName: string;
    birthdate: string;
    phoneNumber?: string;
}

export interface CreateProfileEndpointResponseModel {
    id: string;
}

export interface RefreshTokensEndpointResponseModel {
    accessToken: string;
}

export interface FetchUserInfoEndpointResponseModel {
    accountId: string;
    resourceId: string;
    email: string;
    displayName?: string;
    accountStatus: AccountStatus;
    emailStatus: EmailStatus;
}