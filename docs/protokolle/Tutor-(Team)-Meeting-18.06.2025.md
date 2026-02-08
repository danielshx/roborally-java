# Tutor-(Team)-Meeting 18.06.2025 13:00-14:30

## 1. Roboterbilder

- Keine passenden Roboterbilder gefunden.
- Vorschläge: Bilder generieren (z.B. Bildbearbeitungsprogramm, ChatGPT), Spiel ausleihen und einscannen, Bilder aus dem Internet herunterladen.
- Nutzung von ChatGPT zur Generierung wird erwähnt.

## 2. Spielablauf (Login, Roboterwahl, Lobby, Chat)

- Nach dem Login erfolgt direkt die Roboterauswahl.
- In der Lobby wird der ausgewählte Roboter mit Bild angezeigt, bevor der Chat betreten wird. Die Lobby kann sich optisch an Fortnite orientieren, inkl. Anzeige der gewählten Roboter und Option zur KI-Hinzufügung.
- Chat ist optional auch in der Lobby verfügbar, evtl. über Button mit Popup-Fenster. Chat funktioniert visuell bereits.

## 3. Login-Details

- Notwendigkeit eines Geburtsdatums beim Login wird hinterfragt.
- Usernamen dürfen doppelt sein, Roboter müssen einzigartig sein.

## 4. Tutor-Meeting

- Tutor war abwesend.
- Team wartete bis 13:30, dann teilweise Verabschiedung.
- Kai und Kilian blieben bis 14:30.

## 5. Technische Aspekte

- Client und Server müssen vollständig entkoppelt sein; Client erhält nur Objekte zur Darstellung, keine Spiellogik.
- Diskussion über Sinnhaftigkeit einer statischen Methode in der Message Factory.
- Nach Map-Auswahl erhält Client ein 2D-Array vom Server für das Board-Rendering (bereits implementiert).
- Speicherung des 2D-Arrays als JSON-String auf Serverseite ist möglich.
- Aktuell funktioniert nur der Chat visuell; einfache KI soll bis nächsten Sonntag implementiert werden.
- Upgrade-Phase wird vorerst ignoriert (nicht im 1.0-Protokoll).
- Bedeutung der Variable "is on board" für den Reboot-Mechanismus wurde diskutiert.

---

_Ende des Meetings_