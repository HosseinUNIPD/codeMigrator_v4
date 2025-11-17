# Hints on writing Plant UML macros in confluence

Confluence allows for embedding UML diagrams into pages using `Plant UML Macro` or `Plant UML Render Macro`.  (Difference here is that the latter one would let you embed other macros in the same place as well.)

# Resources that may help you writing Plant UML macros

This page provides you with additional resources that helps you writing such macros. 

*   Official [Plant UML Language Specification](http://plantuml.com/de/sitemap-language-specification)
*   Official [Plant UML guide](http://plantuml.com/de/guide) . Alternatively, you can meet Marvin in the new [Plant UML Hitchhiker's Guide](https://crashedmind.github.io/PlantUMLHitchhikersGuide/)
*   [Examples for sequence diagrams](http://plantuml.com/sequence-diagram)
*   [Plant UML cheat sheet](https://ogom.github.io/draw_uml/plantuml/)

  

# Designing Plant UML macros online

One of the most problematic issues with writing PlantUML macros is that you won't get direct feedback, if you make mistakes. If you designed your macros in confluence directly, you would have to either "update" or "preview" current page to see the outcome. 

You can setup your local environment to edit and render PlantUML macros as well. There is a java-based tool that would monitor text files and render them, so you just need to save your editor content. All integrations are describe [here](https://plantuml.com/de/running).

> [!INFO]
> However, easiest way to design Plant UML macros is to use an online editor like this: [https://liveuml.com/](https://liveuml.com/).
> (There is also an official online editor, but it is less comfortable: [http://www.plantuml.com/plantuml/uml/](http://www.plantuml.com/plantuml/uml/)