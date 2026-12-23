package com.erudika.para.persistence;

import com.erudika.para.cache.MockCache;
import com.erudika.para.core.Sysprop;
import com.erudika.para.utils.Pager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Characterization tests for {@link MockDAO} and {@link MockCache}.
 */
public class MockDAOMockCacheCharacterizationTest {

	private static Sysprop sp(String id, String name) {
		Sysprop s = new Sysprop(id);
		s.setName(name);
		return s;
	}

	@Test
	public void testDaoCreateReadUpdateDelete() {
		MockDAO dao = new MockDAO();
		String app = "charapp-crud";
		assertNull(dao.create(app, null));
		assertEquals("a1", dao.create(app, sp("a1", "one")));
		Sysprop r = dao.read(app, "a1");
		assertNotNull(r);
		assertEquals("one", r.getName());
		assertEquals(app, r.getAppid());
		assertNull(dao.read(app, null));
		assertNull(dao.read(" ", "a1"));
		assertNull(dao.read(app, "missing"));

		Sysprop upd = sp("a1", "two");
		dao.update(app, upd);
		assertEquals("two", ((Sysprop) dao.read(app, "a1")).getName());
		assertNotNull(upd.getUpdated());

		dao.delete(app, upd);
		assertNull(dao.read(app, "a1"));
	}

	@Test
	public void testDaoBatchAndPaging() {
		MockDAO dao = new MockDAO();
		String app = "charapp-batch";
		List<Sysprop> objs = new ArrayList<>();
		objs.add(sp("b3", "c"));
		objs.add(sp("b1", "a"));
		objs.add(sp("b2", "b"));
		dao.createAll(app, objs);

		Map<String, Sysprop> all = dao.readAll(app, Arrays.asList("b2", "zz", "b1"), true);
		assertEquals(Arrays.asList("b2", "b1"), new ArrayList<>(all.keySet()));
		assertTrue(dao.readAll(app, null, true).isEmpty());

		Pager pager = new Pager(2);
		List<Sysprop> page1 = dao.readPage(app, pager);
		assertEquals(2, page1.size());
		assertEquals("b1", page1.get(0).getId());
		assertEquals("b2", page1.get(1).getId());
		assertEquals(2, pager.getCount());
		assertEquals("b2", pager.getLastKey());
		List<Sysprop> page2 = dao.readPage(app, pager);
		assertEquals(1, page2.size());
		assertEquals("b3", page2.get(0).getId());
		assertTrue(dao.readPage(" ", null).isEmpty());

		dao.deleteAll(app, Arrays.asList(sp("b1", "x"), sp("nope", "y")));
		assertNull(dao.read(app, "b1"));
		assertNotNull(dao.read(app, "b2"));
	}

	@Test
	public void testCache() {
		MockCache c = new MockCache();
		String app = "charapp-cache";
		assertFalse(c.contains(app, "k"));
		assertFalse(c.contains(" ", "k"));
		c.put(app, "k", "v");
		c.put(app, "n", null);
		c.put(app, " ", "x");
		assertTrue(c.contains(app, "k"));
		assertFalse(c.contains(app, "n"));
		assertEquals("v", c.get(app, "k"));
		assertNull(c.get(app, null));

		// non-positive ttl means no expiry
		c.put(app, "t", "tv", 0L);
		assertEquals("tv", c.get(app, "t"));
		// long ttl is not expired
		c.put(app, "t2", "tv2", 3600L);
		assertEquals("tv2", c.get(app, "t2"));

		List<String> ids = new ArrayList<>(Arrays.asList("k", null, "zz", "t"));
		Map<String, String> got = c.getAll(app, ids);
		assertEquals(Arrays.asList("k", "t"), new ArrayList<>(got.keySet()));
		// getAll removes null entries from the caller's list
		assertEquals(Arrays.asList("k", "zz", "t"), ids);

		c.remove(app, "k");
		assertNull(c.get(app, "k"));
		c.removeAll(app, Arrays.asList("t", null));
		assertNull(c.get(app, "t"));
		c.removeAll(app);
		assertNull(c.get(app, "t2"));
	}
}
