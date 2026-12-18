# Chartstore V1
- /{unique ID}
- - audio.opus
- - chart.neko  
ID form:
- l_[128-bit value] <- locally created charts
- s_[128-bit value] <- server-backed charts  
ID is generated either on adding a local file (for local charts) or when uploading a new chart to the server (for server-backed charts)
The ID is generated fully at random and is checked against other currently assigned IDs and re-rolled if it collides which should be unlikely enough to never end up in a loop
