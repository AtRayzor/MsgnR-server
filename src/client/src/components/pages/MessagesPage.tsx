import {Typography, Button, Column} from "@affine-ui/react/components"
import {Link} from "react-router";

export function MessagesPage(){
    return (<main>
        <Column justifyContent="center" alignItems="center">
            <Column gap={24}>
                <Typography component="h1" variant="display" size="lg">
                    Messages Page
                </Typography>
                <Button to="/" component={Link} variant="tonal">
                    Return home
                </Button>
            </Column>
        </Column>
    </main>)
}