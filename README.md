# IdleScreenPhone

- Orbit Terminal Emulator to speed up building modules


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



- add allowBadge etc to every module.
- TxnRef Module
- Physical Keyboard input etc
- may need to remove widget timeouts? or Fix it to work!

Layout
- do we need extra sections above and below banner?
- should header section have a max height?



- doco theme
- doTx API  --> Scott
- DoREstCall --> Scott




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
  - landscape left and right panes definable in Dp or Percent.




 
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




