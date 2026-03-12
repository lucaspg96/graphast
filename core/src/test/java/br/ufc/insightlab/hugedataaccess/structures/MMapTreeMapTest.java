package br.ufc.insightlab.hugedataaccess.structures;

import br.ufc.insightlab.hugedataaccess.util.FileUtils;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class MMapTreeMapTest {
	
	private static MMapMap map;

	@BeforeClass
	public static void setUpBeforeClass() throws Exception {
		String dir = "treeMap/";
		File dirFile = new File(dir);
		if (dirFile.exists()) {
			FileUtils.delete("treeMap/treeMap.mmap");
			FileUtils.delete("treeMap/");
		}
		map = new MMapTreeMap("treeMap/");
		map.put(1l, 4l);
		map.put(4l, 3l);
		map.put(3l, 5l);
		map.put(9l, 1l);
	}
	
	@Test
	public void testContains() {
        assertTrue("Contains Test 1", map.containsKey(1l));
        assertFalse("Contains Test 2", map.containsKey(20l));
        assertFalse("Contains Test 3", map.containsKey(33l));
        assertTrue("Contains Test 4", map.containsKey(9l));
	}

	@Test
	public void testSize() {
		long size = map.size();
		map.put(10l, 10l);
		map.put(2l, 2l);
		assertEquals("Size Test 2", size + 2, map.size(), 0);
	}

	@Test
	public void testGet() {
		assertEquals("Get Test 1", 4l, map.get(1l), 0);
		assertEquals("Get Test 2", 3l, map.get(4l), 0);
		assertEquals("Get Test 3", 5l, map.get(3l), 0);
		assertEquals("Get Test 4", 1l, map.get(9l), 0);
	}

	@Test
	public void testPut() {
		map.put(8l, 100l);
		assertEquals("Put Test 1", 100l, map.get(8l), 0);
		map.put(9l, 99l);
		assertEquals("Put Test 2", 99l, map.get(9l), 0);
	}
	
	/*@Test
	public void bigTest() {
		for (long i = 0; i < 100000; i++) {
			map.put(i, i);
		}
		assertEquals("Big test", 82734l, map.get(82734l), 0);
	}*/

}
