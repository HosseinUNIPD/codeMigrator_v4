function switchlayer(Layer_Name)
{
  var GECKO = document.getElementById? 1:0 ;
  var NS = document.layers? 1:0 ;
  var IE = document.all? 1:0 ;

  if (GECKO)
       {document.getElementById(Layer_Name).style.display=
	   (document.getElementById(Layer_Name).style.display=='block') ? 'none' : 'block';}
  else if (NS)
       {document.layers[Layer_Name].display=(document.layers[Layer_Name].display==
	   'block') ? 'none' : 'block';}
  else if (IE)
       {document.all[Layer_Name].style.display=(document.all[Layer_Name].style.display==
	   'block') ? 'none' : 'block';}
}

 function hideLayer(layerName) {
   //DOM
   if(document.getElementById)
      document.getElementById(layerName).style.visibility='hidden';
   //IE
   if(document.all)
      document.all[layerName].style.visibility='hidden';
   //Netscape4.x ohne Garantie
   if(document.layers)
   document.layers[layerName].style.visibility='hidden';
 }

 function showLayer(layerName) {
   //DOM
   if(document.getElementById)
      document.getElementById(layerName).style.visibility='visible';
   //IE
   if(document.all)
      document.all[layerName].style.visibility='visible';
   //Netscape4.x ohne Garantie
   if(document.layers)
   document.layers[layerName].style.visibility='visible';
 }

 function showMenu(layerName) {
   //DOM
   if(document.getElementById)
      document.getElementById(layerName).style.visibility='visible';
   //IE
   if(document.all)
      document.all[layerName].style.visibility='visible';
   //Netscape4.x ohne Garantie
   if(document.layers)
   document.layers[layerName].style.visibility='visible';
 }

function CleanMenu() {
	//DOM
   if(document.getElementById)
	{
      	document.getElementById('menu1').style.visibility='hidden';
		document.getElementById('menu2').style.visibility='hidden';
		document.getElementById('menu3').style.visibility='hidden';
	}
   //IE
   if(document.all)
	{
		document.all['menu1'].style.visibility='hidden';
		document.all['menu2'].style.visibility='hidden';
		document.all['menu3'].style.visibility='hidden';
	}
   //Netscape4.x ohne Garantie
   if(document.layers)
	{
			document.layers['menu1'].style.visibility='hidden';
			document.layers['menu2'].style.visibility='hidden';
			document.layers['menu3'].style.visibility='hidden';
	}
}

function CleanLayers() {

	//DOM
   if(document.getElementById)
	{
      	document.getElementById('layer1').style.visibility='hidden';
      	document.getElementById('layer2').style.visibility='hidden';
		document.getElementById('layer3').style.visibility='hidden';
		document.getElementById('layer4').style.visibility='hidden';
		document.getElementById('layer5').style.visibility='hidden';
		document.getElementById('layer6').style.visibility='hidden';
		document.getElementById('layer7').style.visibility='hidden';
		document.getElementById('layer8').style.visibility='hidden';
		document.getElementById('layer9').style.visibility='hidden';
		document.getElementById('layer10').style.visibility='hidden';
		document.getElementById('layer11').style.visibility='hidden';
		document.getElementById('layer12').style.visibility='hidden';
	}

   //IE
   if(document.all)
	{
		document.all['layer1'].style.visibility='hidden';
		document.all['layer2'].style.visibility='hidden';
		document.all['layer3'].style.visibility='hidden';
		document.all['layer4'].style.visibility='hidden';
		document.all['layer5'].style.visibility='hidden';
		document.all['layer6'].style.visibility='hidden';
		document.all['layer7'].style.visibility='hidden';
		document.all['layer8'].style.visibility='hidden';
		document.all['layer9'].style.visibility='hidden';
		document.all['layer10'].style.visibility='hidden';
		document.all['layer11'].style.visibility='hidden';
		document.all['layer12'].style.visibility='hidden';
	}
   //Netscape4.x ohne Garantie
   if(document.layers)
	{
			document.layers['layer1'].style.visibility='hidden';
			document.layers['layer2'].style.visibility='hidden';
			document.layers['layer3'].style.visibility='hidden';
			document.layers['layer4'].style.visibility='hidden';
			document.layers['layer5'].style.visibility='hidden';
			document.layers['layer6'].style.visibility='hidden';
			document.layers['layer7'].style.visibility='hidden';
			document.layers['layer8'].style.visibility='hidden';
			document.layers['layer9'].style.visibility='hidden';
			document.layers['layer10'].style.visibility='hidden';
			document.layers['layer11'].style.visibility='hidden';
			document.layers['layer12'].style.visibility='hidden';
	}
 }

 function highlightMenu(menuName) {
	      document.getElementById('menu1_1').style.color='white';
	      document.getElementById('menu1_2').style.color='white';
	      document.getElementById('menu1_3').style.color='white';
	      document.getElementById(menuName).style.color='black';
}

 function highlightMenu2(menuName2) {
	      document.getElementById('menu2_1').style.color='white';
	      document.getElementById('menu2_2').style.color='white';
	      document.getElementById('menu2_3').style.color='white';
	      document.getElementById('menu2_4').style.color='white';
	      document.getElementById('menu2_5').style.color='white';
	      document.getElementById('menu2_6').style.color='white';
	      document.getElementById('menu2_7').style.color='white';
	      document.getElementById('menu2_8').style.color='white';
//	      document.getElementById('menu2_9').style.color='white';
	      document.getElementById('menu2_10').style.color='white';
	      document.getElementById('menu2_11').style.color='white';
	      document.getElementById(menuName2).style.color='black';
}
