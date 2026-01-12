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
- AddCard Api for modules to add card logos to be constructed into a card jpg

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
    - add or remove from within the module at any time
    - can be defined in payload.json
    - Simple Button to launch an app instead of using larger Launch Bar

  ## Advertising Section
  - defined in payload.json
  - onClick option to launch an app.
  - images and videos in a list

## Launch Bar
  - defined in the json payload
  - Icons to launch apps in a traditional way.

## Floating icons
  - icons that fly around the screen
  - no great use for them!
  
    

## TODO:

- Find a use for the insects
  - add a Module Api to control how many insects and there type?
- Idle Screen Popups   --- What for?
    - forced takeover of the screen to ask a question

- badges need to draw more compact across the screen or become a module!
  - badges could then be clickable!
- Widget enhancements
  - make the quick launch Bar a widget?
  - make the Badges a widget?
     - the module could define where it lives on the screen then. 
     - it could also be am option in the Banner Module?
  - Time could be a module?
    - modules don't have ability to free draw yet.
    - new render types to draw Time etc...
- Server Side Widgets
  - have a PayApp Module that looks for payload updates
- IdleScreen code re-use.
  - have the ideleScreen code independent from the PayApp. 
  - make the PayApp an interface that the IdleScreen calls.
  

  
### Modules to do:
- PayApp Module
  - looks for json payload updates from TMS
- Bricked Module
  - onTxn --> reject if present
  - onModuleEnbable --> set flying bricks in motion.
  - onModuleDisable --> stop flying bricks
- Banner Module
  - collects the card images after the modules have added them
  - builds a cards accepted picture and publishes it for the GetCard Screen
  - creates a banner for the top of the terminal that includes:
     - Banner picture from TMS ( bank logo or PayFac Logo)  
     - Cards accepted picture
  - could have an option to show badges here

- ShortCuts Module
    - add/remove shortcuts to the idle screen
    - each shortcut launches an app
    - add to launch Bar or Quick Launch Bar
- Advertising App
  - initial config on payload.json
  - check for Ad changes on the Health Message Response. 
  - Then override initial config with changed settings forever
  - Time of Day ads handled by this module
- Gift Card App 
    - intercept OnCardRead
    - change Engine.
    - intercept OnPrint
    - modify receipt
    - intercept OnMpos2Response
    - setup the POS response?
- Tru-Rating
    - OnTxnRatingStart --> show pre-sale screen if required
    - OnTxnRstingEnd --> show post-sale screen if required
- SplitBill
  - onTxnStart --> show split screen and remember the total amount
  - onPrint --> add total amount line to the receipt. $45.00 Paid of $150.00
  - OnPayAppReturn --> prompt again if we still have money to split.

- Promotion Widget?
  - is this just the ads Module with a widget?



- Events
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




