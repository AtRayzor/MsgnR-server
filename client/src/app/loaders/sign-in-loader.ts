import {type LoaderFunctionArgs, redirect} from "react-router";
import {updateSignInStep} from "@services/accounts/sign-in.ts";

export function signInLoader({params: {step}}: LoaderFunctionArgs){
    if(!step){
        throw redirect("/public/auth/sign-in/identity");
    }

    console.log(step);
    updateSignInStep(step);
}