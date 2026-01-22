import "./auth-card.scss";
import { type FormEventHandler, type ReactNode } from "react";
import { Card, Column, Row, Typography } from "@affine-ui/react/components";

interface AuthCardPropsBase {
  title?: string;
  headerSupportText?: ReactNode;
  children?: ReactNode;
}

interface AuthCardBaseProps extends AuthCardPropsBase {
  scopeClassName?: string;
}

export interface AuthCardProps extends AuthCardPropsBase {
  actionsLeading?: ReactNode;
  actionsTrailing?: ReactNode;
}

export interface AuthFormCardProps extends AuthCardPropsBase {
  onSubmit?: FormEventHandler<HTMLFormElement>;
  actions?: ReactNode;
  authActions?: ReactNode;
}

function AuthCardBase({
  title,
  headerSupportText,
  scopeClassName,
  children,
}: AuthCardBaseProps) {
  return (
    <div className="authCardScope">
      <div className={scopeClassName}>
        <Card className="auth-card" title="Registration Info">
          <div className="brand">Brand</div>
          <Column wrapperClassName="supporting-wrapper">
            <Column
              component="header"
              wrapperClassName="header-wrapper"
              gap={4}
            >
              {title && (
                <Typography
                  variant="headline"
                  size="md"
                  component="h1"
                  color="onSurface"
                >
                  {title}
                </Typography>
              )}
              {headerSupportText && (
                <Typography
                  variant="body"
                  size="lg"
                  color="onSurfaceVariant"
                  className="support-text"
                >
                  {headerSupportText}
                </Typography>
              )}
            </Column>
          </Column>
          {children}
        </Card>
      </div>
    </div>
  );
}

export function AuthCard({
  actionsLeading,
  actionsTrailing,
  children,
  ...remaining
}: AuthCardProps) {
  return (
    <AuthCardBase scopeClassName="standardAuthCardScope" {...remaining}>
      <div className="content-wrapper">{children}</div>
      <Row wrapperClassName="actions" justifyContent="space-between">
        <Row>{actionsLeading}</Row>
        <Row>{actionsTrailing}</Row>
      </Row>
    </AuthCardBase>
  );
}

export function AuthFormCard({
  actions,
  onSubmit,
  authActions,
  children,
  ...remaining
}: AuthFormCardProps) {
  return (
    <AuthCardBase scopeClassName="authFormCardScope" {...remaining}>
      <div className="content-wrapper">
        <form className="form" onSubmit={onSubmit}>
          <div className="form-container">
            <Column gap={16}>
              {children}
              {authActions}
            </Column>
          </div>
          {actions && <Row wrapperClassName="actions">{actions}</Row>}
        </form>
      </div>
    </AuthCardBase>
  );
}
