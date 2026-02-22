# IdleScreenPhone

- Orbit Terminal Emulator to speed up building modules

## Features:
- modules defined close to real PayApp
- modules drive idleScreen with an interface
- Settings Page
  - simulates a TMS Logon Response
  - UI to add/remove modules
  - persistent storage of modules
- custom card buttons on GetCard screen
  - onCardRead event fires when pressed with cardType set to value to indicate the button pressed.
- Receipt Patching system to allow modules to add or remove sections from a receipt that will be built by the payApp.
- HostLink Custom Data - modules can add Json data to the message that will be sent to the HostLink
- AddCard Api for modules to add card logos to be constructed into a card jpg
- Secondary Screen API implemented for modules to use

## widgets
  - add or remove from within module at any time
  - single, double, triple or full width
  - json render definition
    - images, text, progress bar
  - onclick to launch an app
  - 3 Widget Sections
    - above System Bar
    - Below System Bar
    - Below Advertising Section

## System Bar
  - Banner
     - defined by TMS.
     - drawn above the time
  - System Icons
    - app defines an icon.
    - It should go in Android system bar.
    - only draw above the time if terminal does not support android bar.
  - time
  - date
  - Menu Icon ( size and icon)
  - App Badges
    - add or remove from within module at any time
    - icon and text
    - 3 per row or grows to suit the screen
    - location options
  - Quick Launch Bar
    - add or remove from within the module at any time
    - Simple Button to launch an app instead of using larger Launch Bar

  ## Advertising Section
  - onClick option to launch an app.
    - from Configuration settings on TMS
  - Images etc sent from TMS to Advertising Module
  - images and videos in a list

## Launch Bar
  - Icons to launch apps in a traditional way.
  - defined from TMS or theme

## Floating icons
  - icons that fly around the screen

## TODO:

- secondary screen removeOnExit not working automatically.
   - mostly an issue in the demo.
   - to work during a sale, modules must be manually removed
   - or let modules remove it on their own.

- Secondary Screen Idle Layout
   - configured by TMS
   - either:
     - send the entire widget down
     - send flags (card logo, banner, time, etc) and let the module build the widget
     - or Both



- UDP for client to find the Terminal

PayApp
- Divorce events from the Screens.
  - Future --> PayApp screens from a PayApp Module, not IdleScreen.


- Vars for Language Module
- GetCard Language select works for the sale only
- Fix screens during a sale
- Fix ThemedText to actually take the correct style and work it out.
- launchBar on side scrolls??


- implement default directories
- generate theme manifest using ModuleVars
- physical keyboard input




- add allowBadge etc to every module.
- TxnRef Module
- Physical Keyboard input etc
- may need to remove widget timeouts? or Fix it to work!

- doco theme
- doTx API  --> Scott
- DoREstCall --> Scott

Layout
- landscape sections?
- launchBar on left or right. --> Done
- columns or rows?



### Changes Made
- iconOverlay in badges and SimpleEmoji- allows Emoji over emoji
- language Module interface to TMS
- date now adheres to show instead of aboveTime for removing it.
- allowBadge etc is now a part of the Manifest. SupportBadges is fixed bool from Module only
- defaultSection in widgets style defines where module widgets go by default
  - modules can override this, but probably not a good idea!
- leftPane and rightPane sections added to the layout
  - defined in widget width
- Card Logo can now go on the left or right pane.
  - can also disable scrolling when drawn on widget panes to draw down the widget.
- GetCardScreen implements the PayScreen interface
  - callbacks to draw sections
  - screen decides what goes where.
  - default SaleBanner from theme




 
### Modules to do:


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
- Hardware Testing App
  - test printer, crypto, card readers etc...

- News Headlines Module.
   - draw widget with latest headlines from THS
   - click show a QR code with a link to the article.
   - vert similar to the offers module.
  

# Notes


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
- the idleScreen is broken into many re-usable parts




