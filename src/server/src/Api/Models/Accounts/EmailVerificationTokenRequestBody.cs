using Microsoft.AspNetCore.Mvc;

namespace MessageR.Server.Api.Models.Accounts;

public sealed partial record EmailVerificationTokenEndpointRequestModel(string Token);
