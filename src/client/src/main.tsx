import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import App from './App.tsx'
import {bootstrapUserState} from "@services/accounts/account-loaders.ts";


bootstrapApp();
function bootstrapApp(){
     bootstrapUserState().then();

    createRoot(document.getElementById('root')!).render(
        <StrictMode>
            <App />
        </StrictMode>,
    )
}

