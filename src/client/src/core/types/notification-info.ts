import type {AlertSeverity} from "@affine-ui/react/components";

export interface NotificationInfo {
    severity: AlertSeverity;
    title?: string;
    message: string;
}