import {updateSignInStep} from "@services/accounts/sign-in";
import {type LoaderFunctionArgs, redirect} from "react-router";

export function signInLoader({params: {step}}: LoaderFunctionArgs){
    if(!step){
        throw redirect("/public/auth/sign-in/identity");
    }

    updateSignInStep(step);
}