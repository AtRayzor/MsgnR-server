# Change Log

All notable changes to this project will be documented in this file. See [versionize](https://github.com/versionize/versionize) for commit guidelines.

<a name="0.0.0"></a>
## [0.0.0](https://www.github.com/AtRayzor/MsgnR-server/releases/tag/v0.0.0) (2026-12-22)

### Features

* implement client side auth functionality ([a7ffca3](https://www.github.com/AtRayzor/MsgnR-server/commit/a7ffca33d78b49e922a6c9dccdfa48f49cfbd93d))
* implement functionality to manage multiple back stacks ([e06e9aa](https://www.github.com/AtRayzor/MsgnR-server/commit/e06e9aae68684b3314ae55606f1bffbc04e3df89))
* implement route normalization util ([6388d15](https://www.github.com/AtRayzor/MsgnR-server/commit/6388d1537079a38603d4f80c7ce92131187cfd33))
* implement S3 compatible storage integration for Aspire 13 ([edd4bba](https://www.github.com/AtRayzor/MsgnR-server/commit/edd4bbacec9af0a07a3823c495f42efbb9077604))
* initialize android app ([d3b4df8](https://www.github.com/AtRayzor/MsgnR-server/commit/d3b4df842adef043b731837a1894da9435d91910))
* rebuild mobile app ([2a667c5](https://www.github.com/AtRayzor/MsgnR-server/commit/2a667c5751804ed95063759f3cbebdc3522b060f))
* set up monorepo structure ([325de89](https://www.github.com/AtRayzor/MsgnR-server/commit/325de89a28db349c307f5a8f58aa779fd89452d0))
* split monorepo into smaller repos to ease distribution ([2e3021e](https://www.github.com/AtRayzor/MsgnR-server/commit/2e3021eb8be767a38aec8cee364f3d8a9c5b503d))
* update integrations and configurations ([cec59da](https://www.github.com/AtRayzor/MsgnR-server/commit/cec59da268357d2d246e66747d4a62a7c3cc8b79))
* update models and endpoints to facilitate data sync ([75188ee](https://www.github.com/AtRayzor/MsgnR-server/commit/75188eee8e893727a4e762bd8df4abb107a509a9))
* **client:** complete inial client auth dev ([a8e869b](https://www.github.com/AtRayzor/MsgnR-server/commit/a8e869b25f60e037695f6406c14ce4f275d6d082))
* **client:** implement core authentication functionality ([24b31a3](https://www.github.com/AtRayzor/MsgnR-server/commit/24b31a36fe037d565aa1425dfe9dda62c4ec9d17))
* **client:** implement UI and client side functionality for conversations and messages ([fd78c6a](https://www.github.com/AtRayzor/MsgnR-server/commit/fd78c6a95eaadad06a8e3516770fa4aee3236284))
* **fix:** return partial response before onboarding is completed ([491bec4](https://www.github.com/AtRayzor/MsgnR-server/commit/491bec47e6c69aaa2ae4cbf8f4057a39b9659265))
* **host:** update environment varialble and configure test environment ([2764a0f](https://www.github.com/AtRayzor/MsgnR-server/commit/2764a0f62c2e5d014b9c610e2316f3c51bc024b9))
* **mobile:** configure local server URLs ([ba4dad9](https://www.github.com/AtRayzor/MsgnR-server/commit/ba4dad9662c2a4f0ed2dba5e9e20ef1f8f85399b))
* **mobile:** implement basic app authentication ([ebb5250](https://www.github.com/AtRayzor/MsgnR-server/commit/ebb5250634e46fb08de5e2cf6cb0476a0af419b6))
* **mobile:** implement chat layouts and components ([066bb0f](https://www.github.com/AtRayzor/MsgnR-server/commit/066bb0fb4a59b4d3be7dd56dedc97081484e0e3d))
* **mobile:** implement group chat functionality ([0cf0894](https://www.github.com/AtRayzor/MsgnR-server/commit/0cf089486fdfad84ab6fd0ff483ca77d1aab3942))
* **mobile:** implement responsive layouts ([dc1e014](https://www.github.com/AtRayzor/MsgnR-server/commit/dc1e014690b8137fafab892dbd0866593d1b79c8))
* **mobile:** integrate hub and chat endpoints with mobile client ([f53ebc6](https://www.github.com/AtRayzor/MsgnR-server/commit/f53ebc617f80af7959f58a464b4d4b144071382a))
* **server:** implement core authentication endpoints ([6a9e913](https://www.github.com/AtRayzor/MsgnR-server/commit/6a9e913467fecb9aec299dd0aa56d71a4df4c6c0))
* **server:** return more appropriate HTTP status code ([8d5ad78](https://www.github.com/AtRayzor/MsgnR-server/commit/8d5ad7850665deec4b3cb485b4200efb7de52249))
* **server:** set up API endpoints and hub methods to conversations (chats) and messages ([9a36681](https://www.github.com/AtRayzor/MsgnR-server/commit/9a3668127f5beffbce115d1e426ab695795dcd96))
* **server:** update API endpoints to accomodate mobile clients ([cc2b1c6](https://www.github.com/AtRayzor/MsgnR-server/commit/cc2b1c6ce09727063422e015d79c3e6f657a3e14))

### Bug Fixes

* add missing property to DTO ([e6adea4](https://www.github.com/AtRayzor/MsgnR-server/commit/e6adea48c51508fb416300322114b2829140c3fb))
* fix typo in sln name. ([c372e1c](https://www.github.com/AtRayzor/MsgnR-server/commit/c372e1cdb3f822028468afefb716686d54b037ea))
* insure timely message delivery ([022f404](https://www.github.com/AtRayzor/MsgnR-server/commit/022f40426f793e09d00deb7d11dc8f32ae78b205))
* resolve invalid type param error ([6e5144d](https://www.github.com/AtRayzor/MsgnR-server/commit/6e5144db3ad056fbf61274ab186a81cf171184d5))
* return messages in the correct order ([d0f30f0](https://www.github.com/AtRayzor/MsgnR-server/commit/d0f30f0357cef5267dbd23d84633a0523a566eeb))
* **mobile:** distribute hub messages to receivers ([8799f58](https://www.github.com/AtRayzor/MsgnR-server/commit/8799f58f3e3af84dba35033b2c99063547617c35))
* **mobile:** prevent unnecessary crashes ([d132a39](https://www.github.com/AtRayzor/MsgnR-server/commit/d132a398c37ff66202863eebc6049e5b196fa80b))
* **mobile:** scope view models to backsack key ([18d952e](https://www.github.com/AtRayzor/MsgnR-server/commit/18d952ece7170eba6545cb688eb59468d48e62b6))
* **mobile:** send navigation notifications to multiple receivers ([06f3da3](https://www.github.com/AtRayzor/MsgnR-server/commit/06f3da3ee12403752ed5b2b8fd615610e2229e89))
* **server:** add heartbeat to SSE connection ([a48932b](https://www.github.com/AtRayzor/MsgnR-server/commit/a48932ba48ef86be62857c756d9fe8f00ee13491))
* **server:** add missing argument after model change ([00d1038](https://www.github.com/AtRayzor/MsgnR-server/commit/00d1038f566ff6f92c00e0c516e20523c08fc119))
* **server:** register missing service ([c4c9e77](https://www.github.com/AtRayzor/MsgnR-server/commit/c4c9e774712089319b02d91c3fa11f61ce026a47))
* **server:** return correct sender id type ([d9281b2](https://www.github.com/AtRayzor/MsgnR-server/commit/d9281b2c95d7c043094ed074382f654bb9187d58))
* **server:** update expected SQL output definitions ([295f112](https://www.github.com/AtRayzor/MsgnR-server/commit/295f11270903da78359cb6eb47cb1b529ee2d842))

