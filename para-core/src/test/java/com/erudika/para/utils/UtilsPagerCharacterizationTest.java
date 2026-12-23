package com.erudika.para.utils;

import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Characterization tests for {@link Utils} and {@link Pager}: record current behavior.
 */
public class UtilsPagerCharacterizationTest {

	@Test
	public void testMd5() {
		assertEquals("", Utils.md5(null));
		assertEquals("900150983cd24fb0d6963f7d28e17f72", Utils.md5("abc"));
	}

	@Test
	public void testHmacSHA256() {
		assertEquals("97yD9DBThCSxMpjmqm+xQ+9NWaFJRhdZl0edvC0aPNg=",
				Utils.hmacSHA256("The quick brown fox jumps over the lazy dog", "key"));
	}

	@Test
	public void testBcrypt() {
		assertEquals(null, Utils.bcrypt(null));
		assertFalse(Utils.bcryptMatches(null, "x"));
		assertFalse(Utils.bcryptMatches("x", " "));
		assertFalse(Utils.bcryptMatches("x", "not-a-hash"));
	}

	@Test
	public void testSecurityTokenLength() {
		assertEquals(0, Utils.generateSecurityToken(0).length());
		assertEquals(8, Utils.generateSecurityToken(6).length());
	}

	@Test
	public void testStringHelpers() {
		assertEquals("", Utils.abbreviate(" ", 5));
		assertEquals("hello...", Utils.abbreviate("hello world", 8));
		assertEquals("", Utils.arrayJoin(null, ","));
		assertEquals("a,b", Utils.arrayJoin(Arrays.asList("a", "b"), ","));
		assertEquals("", Utils.stripAndTrim(null));
		assertEquals("Hello World", Utils.stripAndTrim("Hello, World!"));
		assertEquals("hello-world", Utils.noSpaces("  Hello  World ", "-"));
		assertEquals("", Utils.noSpaces(null, "-"));
	}

	@Test
	public void testFormatMessage() {
		assertEquals("Hi Bob", Utils.formatMessage("Hi {0}", "Bob"));
		assertEquals("It's x", Utils.formatMessage("It's {0}", "x"));
		assertEquals("", Utils.formatMessage(" "));
	}

	@Test
	public void testBase64() {
		assertEquals("", Utils.base64enc(null));
		assertEquals("YWJj", Utils.base64enc("abc".getBytes()));
		assertEquals("abc", Utils.base64dec("YWJj"));
		assertEquals("", Utils.base64dec(null));
		assertEquals("_w", Utils.base64encURL(new byte[]{(byte) 0xff}));
	}

	@Test
	public void testUrlEncodeDecode() {
		assertEquals("", Utils.urlEncode(null));
		assertEquals("", Utils.urlDecode(null));
		assertEquals("a+b%26c", Utils.urlEncode("a b&c"));
		assertEquals("a b&c", Utils.urlDecode("a+b%26c"));
	}

	@Test
	public void testNumbers() {
		assertEquals(3, Utils.round(2.5f));
		assertEquals(2.35, Utils.roundHalfUp(2.345), 0.0);
		assertEquals("", Utils.abbreviateInt(null, 1));
		assertEquals("999", Utils.abbreviateInt(999, 1));
		// integer division in abbreviateInt truncates the decimals
		assertEquals("1K", Utils.abbreviateInt(1500, 1));
	}

	@Test
	public void testValidation() {
		assertTrue(Utils.isValidEmail("a@b.com"));
		assertFalse(Utils.isValidEmail("nope"));
		assertFalse(Utils.isValidEmail(null));
		assertFalse(Utils.isValidURL("not a url"));
	}

	@Test
	public void testPager() {
		Pager p = new Pager();
		assertEquals(1, p.getPage());
		assertEquals(0, p.getCount());
		assertTrue(p.isDesc());
		assertEquals(Config._TIMESTAMP, p.getSortby());
		p.setLimit(-5);
		assertEquals(5, p.getLimit());
		p.setSortby("name");
		assertEquals("name", p.getSortby());
		Pager q = new Pager(3, "x", false, 7);
		assertEquals(3, q.getPage());
		assertFalse(q.isDesc());
		assertEquals(7, q.getLimit());
	}
}
