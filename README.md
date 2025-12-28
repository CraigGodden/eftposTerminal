# IdleScreenPhone

- Orbit Terminal Emulator to speed up building modules

## Features:
- modules defined close to real PayApp
- module drive idleScreen with an interface
- Settings Page
  - simulates a TMS Logon Response
  - UI to add/remove modules
- custom card buttons on GetCard screen
  - onCardRead event fires when pressed with cardType set to value to indicate the button pressed.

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
- standalone Module that intercepts OxTxnStart
- Events to add:
  - ???


# Notes
- most of the json payload is not required.
## Sectons of the Payload
  ### modules 
 - defines the activeModules for this demo only.
 - simulate what TMS would send
 - remove for real terminal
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
- IdleScreen drives the onPowerup, but there is no screen for OnPowerUp modules to draw on.
- The PayApp is started by IdleScreen and the START state has to be a screen for Module to be able to draw on.
- Adding events is a pain.
- modules drawing is not how the real system will do it ( I dont think)

## Good Points
- modules are independent of IdleScreen and PayApp.
- modules can update the IdleScreen on the fly.
- modules auto handle new config and it defines the IdleScren info automatically.


# Real App decisions
- how does a module return which state to go to next?
  - transRec.requestedNextState = PayState.RESULT
  - or a different way????
- do we have an advertising App or let it be configured from tms only?
- is App launcher alway on the launch bar.
  - what about integrated? is the menu the apps launcher?



