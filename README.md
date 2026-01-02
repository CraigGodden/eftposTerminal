# IdleScreenPhone

- Orbit Terminal Emulator to speed up building modules

## Features:
- modules defined close to real PayApp
- module drive idleScreen with an interface
- Settings Page
  - simulates a TMS Logon Response
  - UI to add/remove modules
  - persistent storage of modules
- custom card buttons on GetCard screen
  - onCardRead event fires when pressed with cardType set to value to indicate the button pressed.
- Receipt Patching system to allow modules to add or remove sections from a receipt that will be built by the payApp.
- HostLink Custom Data - modules can add Json data to the message that will be sent to the HostLink

## widgets
  - add or remove from within module at any time
  - can be defined in payload.json
  - single width or double width
  - json render definition
    - images, text, progress bar
  - onclick to launch an app

## System Bar
  - System Icons
    - app defines an icon.
    - It should go in Android system bar.
    - only draw above the time if terminal does not support android bar.
  - time
  - date
  - Menu Icon ( size and icon)
  - App Badges
    - add or remove from within module at any time
    - can be defined in payload.json ( maybe )
    - icon and text
    - 3 per row
  - Quick Launch Bar
    - add or remove from within module at any time
    - can be defined in payload.json
    - Simple Button to launch an app instead of using larger Launch Bar

  ## Advertising Section
  - defined in payload.json
  - onClick option to launch an app.
  - images and videos in a list
  - TODO....Should be module driven in future

## Launch Bar
  - defined in the json payload
  - Icons to launch apps in a traditional way.
  - 
    

## TODO:
- Gift Card App 
  - intercept OnTxStart 
    - do entire sale in here
    - go to End State to return to POS?
  - Or...
  - intercept OnCardRead
    - change Engine.
    - intercept OnPrint
      - modify receipt
    - intercept OnMpos2Response
      - setup the POS response?
    - 
  Events to add:
  - ???


# Notes
- most of the json payload is not required.
## Sections of the Payload
### assets 
- stores the base only
### terminal
- not used except for demo
### launch
- not used
### statusBar
- systemLine
    - time -> defines whether to show time
    - date -> defines whether to show date
    - systemIcons
      - Not needed. Use the Android Bar and let apps add to it?
      - this could be module defined.
        - battery
        - signal
        - wifi
        - Pos Online
     - menubutton -> defines menu button appId
    - appLine
      - badges -> initial badges??
      - No needed. Modules can do it themselves.
    - quickLaunch -> apps that are launched on quick launch bar
### launchBar 
- apps on the launch bar
### widgets 
- initial widgets
- NOT needed. Module do this themselves.
### advertising
- vars for an advertising section
- could be implemented in modules??


## Problems with this demo:
- The PayApp is started by IdleScreen
   = each event must come from a screen so it can draw on a screen.
- Adding events is a pain.
   = multiples place in the PayAppScreen as well as plugin code.
- onHealth events cannot draw on the screen.
   - they fire from the IdleScreen and not PayApp, so no screen.
   - if they fire from payApp, there will be screen flicker.
- onPowerUp events cannot use popups reliably.
  - bug....
- requires static list of Modules

## Good Points
- modules are independent of IdleScreen and PayApp.
  - events in module are correct
  - UI in a module is close to how it should be.
- modules can update the IdleScreen on the fly.
- modules auto handle new config and it defines the IdleScren info automatically.
- the idleScreen is mostly re-usable.



# Real App decisions
- how does a module return which state to go to next?
  - transRec.requestedNextState = PayState.RESULT
  - or a different way????
- do we have an advertising App or let it be configured from tms only?
- is App launcher always on the launch bar.
  - what about integrated? is the menu the apps launcher?



