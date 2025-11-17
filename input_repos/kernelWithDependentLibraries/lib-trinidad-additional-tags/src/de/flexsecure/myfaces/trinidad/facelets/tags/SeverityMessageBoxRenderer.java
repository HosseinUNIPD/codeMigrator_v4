package de.flexsecure.myfaces.trinidad.facelets.tags;

import java.io.IOException;

import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.render.Renderer;

import de.flexsecure.myfaces.trinidad.taglib.renderer.UISeverityMessageBox;

public class SeverityMessageBoxRenderer extends Renderer {

	private UISeverityMessageBox wrapped = new UISeverityMessageBox(); 
	
	@Override
	public void decode(FacesContext context, UIComponent component) {
		wrapped.decode(context);
	}

	@Override
	public void encodeBegin(FacesContext context, UIComponent component)
			throws IOException {
		wrapped.encodeBegin(context);
	}

	@Override
	public void encodeChildren(FacesContext context, UIComponent component)
			throws IOException {
		wrapped.encodeChildren(context);
	}

	@Override
	public void encodeEnd(FacesContext context, UIComponent component)
			throws IOException {
		wrapped.encodeEnd(context);
	}

	@Override
	public boolean getRendersChildren() {
		return wrapped.getRendersChildren();
	}

}
