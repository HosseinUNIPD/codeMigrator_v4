<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="f" uri="http://java.sun.com/jsf/core"%>

<f:subview id="waitingLoaderView">

	<div id="popUpLoading" class="loading">
		<div class='uil-ring-css' style='transform:scale(0.79);'>
			<div></div>
		</div>
	</div>

	<style type="text/css">
		<%@ include file="../style/loader.css" %>
	</style>

	<script type="text/javascript">
		<%@ include file="../javascript/loader.js" %>
	</script>

</f:subview>
