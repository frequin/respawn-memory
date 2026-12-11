# Required on both client and server

Although all logic runs on the server, the mod is required on clients: a client without it is refused at connection with a clear message. The client carries the translations (`en_us`, `fr_fr`) and dimension names used by the mod's messages, so a vanilla client would see raw translation keys.
