import {type LoaderFunctionArgs, redirect} from "react-router";
import {type RegistrationPageStep, registrationPageStore} from "@services/accounts/register.ts";

const steps = ["complete", "identity","password", 'verification'] satisfies RegistrationPageStep[] as string[];

export function registrationLoader({params: {step}}: LoaderFunctionArgs){
    const proxy = registrationPageStore.getProxy();
    if(!step) {
        throw redirect(proxy?.step ?? "identity");
    }
    if(!(steps.includes((step)))){
        throw Error("Invalid step");
    }

    registrationPageStore.transform(state => ({...state, step: (step as RegistrationPageStep)}))
}