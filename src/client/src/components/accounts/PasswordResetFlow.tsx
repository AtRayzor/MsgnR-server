import {Button, Column, TextField, Typography} from "@affine-ui/react/components";
import {AuthCard, AuthFormCard} from "@components/accounts/AuthCard.tsx";

function CheckEmailPrompt(){
    return (<div>
        <Column gap={8}>
            <Typography variant="display">Reset Password</Typography>
            <Typography color="onSurfaceVariant">A verification message has been sent to your email address.</Typography>
            <Button variant="text">
                Resend email
            </Button>
        </Column>
    </div>);
}

function PasswordResetForm() {
    return (<AuthFormCard>
    </AuthFormCard>);
}

export function PasswordResetFlow(){

}
