# IdleScreenPhone

- Orbit Terminal Emulator to speed up building modules

## Features:
- modules define as per real PayApp
- Settings Page
  - simulates a TMS Logon Response
  - UI to add/remove modules
- custom card buttons on GetCard screen
  - onCardRead event fires when pressed with cardType set to value to indicate the button pressed.

## TODO:
- standalone Module that intercepts OxTxnStart
- addToSystemBar
- Events to add:
  - onCardRead  - Done.
  - 
- Widgets
  - larger widget option?
- build a weather widget
  - onPowerUp 
    - sets widget on screen
    - sets weather badge
  - onHealthMessage -> updates widget

# Notes
- most of the json payload is not required.
- modules defines the activeModules and is required.
  - the modules can set most of it up themselves after this.
- 
- Sections:
  - assets -> stores the base only
  - terminal -> not used except for demo
  - launch -> not used
  - modules -> this terminals active modules
  - statusBar
    - systemLine
      - time -> defines whether to show time
      - date -> defines whether to show date
      - systemIcons
       - Not needed. Use the Android Bar and let apps add to it?
       - 
      - 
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
  - launchBar -> apps on the launch bar
  - widgets -> initial widgets
    - NOT needed. Module do this themselves.
  - advertising -> vars for an advertising section
    - could be implemented in modules??


# Possible Settings section from TMS
- time
- date
- defaultSettingsAppId
- defaultSettingsIcon

## Problems with this demo:
- IdleScreen drives the onPowerup, but there is no screen for OnPowerUp modules to draw on.
- The PayApp is started by IdleScreen and the START state has to be a screen for Module to be able to draw on.
- Adding events is a pain.
- modules drawing is not how the real system will do it ( I dont think)

## Good Points
- modules are independent of IdleScreen and PayApp.
- modules can update the IdleScreen on the fly.
- modules auto handle new config and it defines the IdleScren info automatically.
- 



