import type {EndpointSignature} from "@infrastructure/EndpointSignature";
import type {
    CreateProfileEndpointRequestModel,
    CreateProfileEndpointResponseModel,
    FetchUserInfoEndpointResponseModel,
    RefreshTokensEndpointResponseModel,
    RegistrationEndpointModel,
    SignInEndpointRequestModel,
    SignInEndpointResponseModel
} from "@services/accounts/account-models";

export interface RegistrationEndpointSignature extends EndpointSignature {
    apiRoute: `/registration`;
    method: "POST";
    request: RegistrationEndpointModel;
    credentials: "include"
}

export interface SignInEndpointSignature extends EndpointSignature {
    apiRoute: `/signin`
    method: "POST";
    request: SignInEndpointRequestModel;
    response: SignInEndpointResponseModel;
    credentials: "include";
}

export interface SignOutEndpointSignature extends EndpointSignature{
    apiRoute: "/signout",
    method: "POST";
    secure: true;
}

export interface CreateProfileEndpointSignature extends EndpointSignature{
    apiRoute: "/accounts/profiles";
    method: "POST";
    request: CreateProfileEndpointRequestModel;
    response: CreateProfileEndpointResponseModel;
    secure: true,
}

export interface RefreshTokensEndpointSignature extends EndpointSignature{
    route: `/accounts/tokens`;
    method: "POST";
    response: RefreshTokensEndpointResponseModel;
    credentials: "include"
}

export interface FetchUserInfoEndpointSignature extends EndpointSignature{
    route: `/accounts/info`;
    method: "GET";
    response: FetchUserInfoEndpointResponseModel;
    secure: true;
}
