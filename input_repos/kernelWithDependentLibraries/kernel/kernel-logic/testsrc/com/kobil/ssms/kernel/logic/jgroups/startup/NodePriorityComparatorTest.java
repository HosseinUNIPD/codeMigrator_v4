package com.kobil.ssms.kernel.logic.jgroups.startup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import com.kobil.ssms.kernel.entity.KernelNode;
import com.kobil.ssms.kernel.entity.KernelNodePK;
import com.kobil.ssms.kernel.presentation.b2b.SsmsNodeType;

public class NodePriorityComparatorTest {

	@Before
	public void setUp() throws Exception {
	}

	private KernelNode createKernelNode(List<KernelNode> kernelNodes, String nodeID, SsmsNodeType nodeType) {

		KernelNode node = new KernelNode();
		kernelNodes.add(node);

		node.setId(new KernelNodePK(nodeID, nodeType));
		node.setInternalHostName(nodeID + ".intern");
		node.setExternalHostName(nodeID + ".extern");

		return node;
	}

	private KernelNode createKernelNode(List<KernelNode> kernelNodes, String nodeID, SsmsNodeType nodeType, boolean hasGossipRouter, int priority) {

		assert (priority >= 0 && priority <= 10);

		KernelNode node = createKernelNode(kernelNodes, nodeID, nodeType);

		node.setHasGossipRouter(hasGossipRouter);
		node.setPriority((byte)priority);

		return node;
	}
	
	@Test
	public void testComparator_sort1() {
		
		List<KernelNode> kernelNodes = new ArrayList<KernelNode>();
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.MGT, true, 1);
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.SVC, true, 1);
		createKernelNode(kernelNodes, "nodeB", SsmsNodeType.MGT);
		createKernelNode(kernelNodes, "nodeC", SsmsNodeType.SVC, true, 2);

		Collections.sort(kernelNodes, new NodePriorityComparator());

		Iterator<KernelNode> ssmsNodeIt = kernelNodes.iterator();
		checkNode(ssmsNodeIt, "nodeA", SsmsNodeType.MGT);
		checkNode(ssmsNodeIt, "nodeA", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeC", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeB", SsmsNodeType.MGT);

		assertFalse(ssmsNodeIt.hasNext());
	}
	
	@Test
	public void testComparator_sort2() {
		
		List<KernelNode> kernelNodes = new ArrayList<KernelNode>();
		createKernelNode(kernelNodes, "nodeC", SsmsNodeType.SVC, true, 3);
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.MGT, true, 3);
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.SVC, true, 3);
		createKernelNode(kernelNodes, "nodeB", SsmsNodeType.MGT);
		createKernelNode(kernelNodes, "nodeE", SsmsNodeType.MGT, false, 10);

		Collections.sort(kernelNodes, new NodePriorityComparator());

		Iterator<KernelNode> ssmsNodeIt = kernelNodes.iterator();		
		checkNode(ssmsNodeIt, "nodeA", SsmsNodeType.MGT);
		checkNode(ssmsNodeIt, "nodeA", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeC", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeB", SsmsNodeType.MGT);
		checkNode(ssmsNodeIt, "nodeE", SsmsNodeType.MGT);

		assertFalse(ssmsNodeIt.hasNext());
	}

	@Test
	public void testComparator_sort3() {

		List<KernelNode> kernelNodes = new ArrayList<KernelNode>();
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.SVC, true, 3);
		createKernelNode(kernelNodes, "nodeB", SsmsNodeType.SVC, false, 9);
		createKernelNode(kernelNodes, "nodeC", SsmsNodeType.SVC, true, 3);
		createKernelNode(kernelNodes, "nodeD", SsmsNodeType.SVC);
		createKernelNode(kernelNodes, "nodeE", SsmsNodeType.SVC, true, 5);
		createKernelNode(kernelNodes, "nodeF", SsmsNodeType.MGT, false, 2);
		createKernelNode(kernelNodes, "nodeF", SsmsNodeType.SVC, false, 8);

		Collections.sort(kernelNodes, new NodePriorityComparator());

		Iterator<KernelNode> ssmsNodeIt = kernelNodes.iterator();
		checkNode(ssmsNodeIt, "nodeA", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeC", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeE", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeF", SsmsNodeType.MGT);
		checkNode(ssmsNodeIt, "nodeB", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeD", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeF", SsmsNodeType.SVC);

		assertFalse(ssmsNodeIt.hasNext());
	}

	@Test
	public void testComparator_sort4() {

		List<KernelNode> kernelNodes = new ArrayList<KernelNode>();
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.SVC, true, 3);
		createKernelNode(kernelNodes, "nodeB", SsmsNodeType.SVC, false, 0);
		createKernelNode(kernelNodes, "nodeC", SsmsNodeType.SVC, true, 1);
		createKernelNode(kernelNodes, "nodeD", SsmsNodeType.SVC);
		createKernelNode(kernelNodes, "nodeE", SsmsNodeType.SVC, true, 0);

		Collections.sort(kernelNodes, new NodePriorityComparator());

		Iterator<KernelNode> ssmsNodeIt = kernelNodes.iterator();
		checkNode(ssmsNodeIt, "nodeC", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeA", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeE", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeB", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeD", SsmsNodeType.SVC);

		assertFalse(ssmsNodeIt.hasNext());
	}
	
	@Test
	public void testComparator_sort5() {

		List<KernelNode> kernelNodes = new ArrayList<KernelNode>();
		createKernelNode(kernelNodes, "nodeA", SsmsNodeType.SVC, true, 0);
		createKernelNode(kernelNodes, "nodeB", SsmsNodeType.SVC, true, 1);
		createKernelNode(kernelNodes, "nodeC", SsmsNodeType.SVC, true, 10);

		Collections.sort(kernelNodes, new NodePriorityComparator());

		Iterator<KernelNode> ssmsNodeIt = kernelNodes.iterator();
		checkNode(ssmsNodeIt, "nodeB", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeC", SsmsNodeType.SVC);
		checkNode(ssmsNodeIt, "nodeA", SsmsNodeType.SVC);

		assertFalse(ssmsNodeIt.hasNext());
	}
	
	private void checkNode(Iterator<KernelNode> ssmsNodeIt, String nodeId, SsmsNodeType nodeType) {
		
		assertTrue(ssmsNodeIt.hasNext());

		KernelNode node1 = ssmsNodeIt.next();
		assertNotNull(node1);

		assertEquals(nodeId, node1.getId().getNodeID());
		assertEquals(nodeType, node1.getId().getNodeType());
	}

}
