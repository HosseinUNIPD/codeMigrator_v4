/**
 * 
 */
package com.kobil.ssms.kernel.logic.logic.servlet;

import jakarta.servlet.annotation.WebServlet;

import com.kobil.ssms.kernel.logic.Constants;

import io.prometheus.client.exporter.MetricsServlet;

/**
 * @author emil
 *
 */
@WebServlet(urlPatterns = Constants.METRICS_ENDPOINT)
public class PrometheusMetricsServlet extends MetricsServlet{

}
