# IdleScreenPhone

- Orbit Terminal Emulator to speed up building modules


## TODO:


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



- add allowBadge etc to every module.
- TxnRef Module
- Physical Keyboard input etc
- may need to remove widget timeouts? or Fix it to work!

Layout
- GetCard screen to draw languages and accesibility in its footer.
- 



- doco theme
- doTx API  --> Scott
- DoREstCall --> Scott




### Changes Made
- Theme definition now defaults most things to non-null default values. 
- MerchantModel Theme overrides per terminal Model.
  - Theme logic finds the correct terminal mode and its merchant overrides.
- Launchable Screen Base to help writing common Launchables.
  - core ScreenBody class could be used to write more Base Screens.
- PayScreenBase
  - action Icons added
  - card Logo option for the bottom
  - theme Style for PayScreen in style.payScreen.style
- ModuleVars now supports a JSON allowedValues list as well as a string list.
  - testModule has an example.
  - manifest generates the allowedValuesJson list




 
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

git archive -o 220226.zip HEAD   




