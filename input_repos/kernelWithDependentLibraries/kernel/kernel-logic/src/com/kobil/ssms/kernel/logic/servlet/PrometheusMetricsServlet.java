/**
 * 
 */
package com.kobil.ssms.kernel.logic.servlet;

import javax.servlet.annotation.WebServlet;

import com.kobil.ssms.kernel.Constants;

import io.prometheus.client.exporter.MetricsServlet;

/**
 * @author emil
 *
 */
@WebServlet(urlPatterns = Constants.METRICS_ENDPOINT)
public class PrometheusMetricsServlet extends MetricsServlet{

}
