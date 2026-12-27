// Protocol Buffers - Google's data interchange format
// Copyright 2008 Google Inc.  All rights reserved.
//
// Use of this source code is governed by a BSD-style
// license that can be found in the LICENSE file or at
// https://developers.google.com/open-source/licenses/bsd

package com.google.protobuf;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.assertThrows;

import com.google.protobuf.Utf8.MobileProcessor;
import com.google.protobuf.Utf8.Processor;
import com.google.protobuf.Utf8.ServerProcessor;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import junit.framework.TestCase;

public class DecodeUtf8Test extends TestCase {
  private static Logger logger = Logger.getLogger(DecodeUtf8Test.class.getName());

  private static final Processor MOBILE_PROCESSOR = new MobileProcessor();
  private static final Processor SERVER_PROCESSOR = new ServerProcessor();

  public void testRoundTripAllValidChars() throws Exception {
    for (int i = Character.MIN_CODE_POINT; i < Character.MAX_CODE_POINT; i++) {
      if (i < Character.MIN_SURROGATE || i > Character.MAX_SURROGATE) {
        String str = new String(Character.toChars(i));
        assertRoundTrips(str);
      }
    }
  }

  // Test all 1, 2, 3 invalid byte combinations. Valid ones would have been covered above.

  public void testOneByte() throws Exception {
    int valid = 0;
    ByteBuffer buffer = ByteBuffer.allocateDirect(1);
    for (int i = Byte.MIN_VALUE; i <= Byte.MAX_VALUE; i++) {
      ByteString bs = ByteString.copyFrom(new byte[] {(byte) i});
      if (bs.isValidUtf8()) {
        valid++;
      } else {
        assertInvalid(bs.toByteArray(), buffer);
      }
    }
    assertEquals(IsValidUtf8TestUtil.EXPECTED_ONE_BYTE_ROUNDTRIPPABLE_COUNT, valid);
  }

  public void testTwoBytes() throws Exception {
    int valid = 0;
    ByteBuffer buffer = ByteBuffer.allocateDirect(2);
    for (int i = Byte.MIN_VALUE; i <= Byte.MAX_VALUE; i++) {
      for (int j = Byte.MIN_VALUE; j <= Byte.MAX_VALUE; j++) {
        ByteString bs = ByteString.copyFrom(new byte[] {(byte) i, (byte) j});
        if (bs.isValidUtf8()) {
          valid++;
        } else {
          assertInvalid(bs.toByteArray(), buffer);
        }
      }
    }
    assertEquals(IsValidUtf8TestUtil.EXPECTED_TWO_BYTE_ROUNDTRIPPABLE_COUNT, valid);
  }

  public void testThreeBytes() throws Exception {
    int count = 0;
    int valid = 0;
    ByteBuffer buffer = ByteBuffer.allocateDirect(3);
    for (int i = Byte.MIN_VALUE; i <= Byte.MAX_VALUE; i++) {
      for (int j = Byte.MIN_VALUE; j <= Byte.MAX_VALUE; j++) {
        for (int k = Byte.MIN_VALUE; k <= Byte.MAX_VALUE; k++) {
          byte[] bytes = new byte[] {(byte) i, (byte) j, (byte) k};
          ByteString bs = ByteString.copyFrom(bytes);
          if (bs.isValidUtf8()) {
            valid++;
          } else {
            assertInvalid(bytes, buffer);
          }
          count++;
          if (count % 1000000L == 0) {
            logger.info("Processed " + (count / 1000000L) + " million characters");
          }
        }
      }
    }
    assertEquals(IsValidUtf8TestUtil.EXPECTED_THREE_BYTE_ROUNDTRIPPABLE_COUNT, valid);
  }

  /** Tests that round tripping of a sample of four byte permutations work. */
  public void testInvalid_4BytesSamples() throws Exception {
    // Bad trailing bytes
    assertInvalid(0xF0, 0xA4, 0xAD, 0x7F);
    assertInvalid(0xF0, 0xA4, 0xAD, 0xC0);

    // Special cases for byte2
    assertInvalid(0xF0, 0x8F, 0xAD, 0xA2);
    assertInvalid(0xF4, 0x90, 0xAD, 0xA2);
  }

  public void testRealStrings() throws Exception {
    // English
    assertRoundTrips("The quick brown fox jumps over the lazy dog");
    // German
    assertRoundTrips("Quizdeltagerne spiste jordb\u00e6r med fl\u00f8de, mens cirkusklovnen");
    // Japanese
    assertRoundTrips("\u3044\u308d\u306f\u306b\u307b\u3078\u3068\u3061\u308a\u306c\u308b\u3092");
    // Hebrew
    assertRoundTrips(
        "\u05d3\u05d2 \u05e1\u05e7\u05e8\u05df \u05e9\u05d8 \u05d1\u05d9\u05dd "
            + "\u05de\u05d0\u05d5\u05db\u05d6\u05d1 \u05d5\u05dc\u05e4\u05ea\u05e2"
            + " \u05de\u05e6\u05d0 \u05dc\u05d5 \u05d7\u05d1\u05e8\u05d4 "
            + "\u05d0\u05d9\u05da \u05d4\u05e7\u05dc\u05d9\u05d8\u05d4");
    // Thai
    assertRoundTrips(
        " \u0e08\u0e07\u0e1d\u0e48\u0e32\u0e1f\u0e31\u0e19\u0e1e\u0e31\u0e12"
            + "\u0e19\u0e32\u0e27\u0e34\u0e0a\u0e32\u0e01\u0e32\u0e23");
    // Chinese
    assertRoundTrips(
        "\u8fd4\u56de\u94fe\u4e2d\u7684\u4e0b\u4e00\u4e2a\u4ee3\u7406\u9879\u9009\u62e9\u5668");
    // Chinese with 4-byte chars
    assertRoundTrips(
        "\uD841\uDF0E\uD841\uDF31\uD841\uDF79\uD843\uDC53\uD843\uDC78"
            + "\uD843\uDC96\uD843\uDCCF\uD843\uDCD5\uD843\uDD15\uD843\uDD7C\uD843\uDD7F"
            + "\uD843\uDE0E\uD843\uDE0F\uD843\uDE77\uD843\uDE9D\uD843\uDEA2");
    // Mixed
    assertRoundTrips(
        "The quick brown \u3044\u308d\u306f\u306b\u307b\u3078\u8fd4\u56de\u94fe"
            + "\u4e2d\u7684\u4e0b\u4e00");
  }

  public void testOverlong() throws Exception {
    assertInvalid(0xc0, 0xaf);
    assertInvalid(0xe0, 0x80, 0xaf);
    assertInvalid(0xf0, 0x80, 0x80, 0xaf);

    // Max overlong
    assertInvalid(0xc1, 0xbf);
    assertInvalid(0xe0, 0x9f, 0xbf);
    assertInvalid(0xf0, 0x8f, 0xbf, 0xbf);

    // null overlong
    assertInvalid(0xc0, 0x80);
    assertInvalid(0xe0, 0x80, 0x80);
    assertInvalid(0xf0, 0x80, 0x80, 0x80);
  }

  public void testIllegalCodepoints() throws Exception {
    // Single surrogate
    assertInvalid(0xed, 0xa0, 0x80);
    assertInvalid(0xed, 0xad, 0xbf);
    assertInvalid(0xed, 0xae, 0x80);
    assertInvalid(0xed, 0xaf, 0xbf);
    assertInvalid(0xed, 0xb0, 0x80);
    assertInvalid(0xed, 0xbe, 0x80);
    assertInvalid(0xed, 0xbf, 0xbf);

    // Paired surrogates
    assertInvalid(0xed, 0xa0, 0x80, 0xed, 0xb0, 0x80);
    assertInvalid(0xed, 0xa0, 0x80, 0xed, 0xbf, 0xbf);
    assertInvalid(0xed, 0xad, 0xbf, 0xed, 0xb0, 0x80);
    assertInvalid(0xed, 0xad, 0xbf, 0xed, 0xbf, 0xbf);
    assertInvalid(0xed, 0xae, 0x80, 0xed, 0xb0, 0x80);
    assertInvalid(0xed, 0xae, 0x80, 0xed, 0xbf, 0xbf);
    assertInvalid(0xed, 0xaf, 0xbf, 0xed, 0xb0, 0x80);
    assertInvalid(0xed, 0xaf, 0xbf, 0xed, 0xbf, 0xbf);
  }

  public void testReplacementCharacter() throws Exception {
    assertRoundTrips("\uFFFD");
    assertRoundTrips("\uFFFD\uFFFD");
    assertRoundTrips("\uFFFDabc");
    assertRoundTrips("abc\uFFFD");
    assertRoundTrips("ascii \uFFFD \u00e6 \u3044 \uD841\uDF0E \uFFFD tail");

    // Valid slice containing U+FFFD surrounded by invalid UTF-8 bytes outside the slice bounds.
    byte[] validWithReplacement = "a\uFFFDb".getBytes(UTF_8);
    byte[] paddedWithInvalid = new byte[validWithReplacement.length + 2];
    paddedWithInvalid[0] = (byte) 0xFF;
    System.arraycopy(validWithReplacement, 0, paddedWithInvalid, 1, validWithReplacement.length);
    paddedWithInvalid[paddedWithInvalid.length - 1] = (byte) 0x80;
    assertDecode(
        "a\uFFFDb", SERVER_PROCESSOR.decodeUtf8(paddedWithInvalid, 1, validWithReplacement.length));
    assertDecode(
        "a\uFFFDb", MOBILE_PROCESSOR.decodeUtf8(paddedWithInvalid, 1, validWithReplacement.length));
    assertDecode("a\uFFFDb", Utf8.decodeUtf8(paddedWithInvalid, 1, validWithReplacement.length));

    // Empty slices on arrays containing invalid UTF-8 bytes.
    assertDecode("", SERVER_PROCESSOR.decodeUtf8(paddedWithInvalid, 0, 0));
    assertDecode("", SERVER_PROCESSOR.decodeUtf8(paddedWithInvalid, paddedWithInvalid.length, 0));
    assertDecode("", Utf8.decodeUtf8(paddedWithInvalid, 0, 0));

    // Heap ByteBuffer with non-zero arrayOffset() slicing valid U+FFFD between invalid bytes.
    ByteBuffer heapSlice =
        ByteBuffer.wrap(paddedWithInvalid, 1, validWithReplacement.length).slice();
    assertDecode(
        "a\uFFFDb", SERVER_PROCESSOR.decodeUtf8(heapSlice, 0, validWithReplacement.length));
    assertDecode(
        "a\uFFFDb", MOBILE_PROCESSOR.decodeUtf8(heapSlice, 0, validWithReplacement.length));
  }

  public void testReplacementCharacterMixedWithInvalidUtf8() throws Exception {
    // Valid U+FFFD (EF BF BD) followed, preceded, or split by invalid UTF-8 sequences.
    assertInvalid(0xef, 0xbf, 0xbd, 0x80);
    assertInvalid(0x80, 0xef, 0xbf, 0xbd);
    assertInvalid(0xff, 0xef, 0xbf, 0xbd);
    assertInvalid(0xef, 0xbf, 0xbd, 0x80, 0xef, 0xbf, 0xbd);
    assertInvalid(0xef, 0xbf, 0xbd, 0xc2);
    assertInvalid(0xef, 0xbf, 0xbd, 0xc0, 0xaf);
    assertInvalid(0xef, 0xbf, 0xbd, 0xe0, 0xa0);
    assertInvalid(0xef, 0xbf, 0xbd, 0xef, 0xbf);
    assertInvalid(0xef, 0xbf, 0xbd, 0xe0, 0x80, 0xaf);
    assertInvalid(0xef, 0xbf, 0xbd, 0xed, 0xa0, 0x80);
    assertInvalid(0xef, 0xbf, 0xbd, 0xed, 0xa0, 0x80, 0xed, 0xb0, 0x80);
    assertInvalid(0xef, 0xbf, 0xbd, 0xf0, 0x90, 0x80);
    assertInvalid(0xef, 0xbf, 0xbd, 0xf4, 0x90, 0x80, 0x80);

    // Non-zero slice offset containing valid U+FFFD + invalid byte.
    byte[] sliceBytes = new byte[] {'a', (byte) 0xef, (byte) 0xbf, (byte) 0xbd, (byte) 0x80, 'z'};
    assertThrows(
        InvalidProtocolBufferException.class, () -> SERVER_PROCESSOR.decodeUtf8(sliceBytes, 1, 4));
    assertThrows(
        InvalidProtocolBufferException.class, () -> MOBILE_PROCESSOR.decodeUtf8(sliceBytes, 1, 4));
    assertThrows(InvalidProtocolBufferException.class, () -> Utf8.decodeUtf8(sliceBytes, 1, 4));

    ByteBuffer invalidHeapSlice = ByteBuffer.wrap(sliceBytes, 1, 4).slice();
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> SERVER_PROCESSOR.decodeUtf8(invalidHeapSlice, 0, 4));

    // Slices that cut a valid U+FFFD byte sequence across the slice boundary must be rejected.
    byte[] validReplacementBytes = "\uFFFD".getBytes(UTF_8);
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> SERVER_PROCESSOR.decodeUtf8(validReplacementBytes, 0, 2));
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> SERVER_PROCESSOR.decodeUtf8(validReplacementBytes, 1, 2));
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> MOBILE_PROCESSOR.decodeUtf8(validReplacementBytes, 0, 2));
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> MOBILE_PROCESSOR.decodeUtf8(validReplacementBytes, 1, 2));
  }

  public void testBufferSlice() throws Exception {
    String str = "The quick brown fox jumps over the lazy dog";
    assertRoundTrips(str, 10, 4);
    assertRoundTrips(str, str.length(), 0);
  }

  public void testInvalidBufferSlice() throws Exception {
    byte[] bytes = "The quick brown fox jumps over the lazy dog".getBytes(UTF_8);
    assertInvalidSlice(bytes, bytes.length - 3, 4);
    assertInvalidSlice(bytes, bytes.length, 1);
    assertInvalidSlice(bytes, bytes.length + 1, 0);
    assertInvalidSlice(bytes, 0, bytes.length + 1);
  }

  public void testAsciiFastPathBoundariesTightAndPaddedBuffers() throws Exception {
    int[] lengths = {0, 1, 2, 3, 4, 5, 7, 8, 9, 15, 16, 17, 31, 32, 33, 64};
    int[] offsets = {0, 1, 3, 7};
    byte[] nonAsciiBytes = {(byte) 0x80, (byte) 0xC2, (byte) 0xE0, (byte) 0xF0, (byte) 0xFF};
    boolean[] paddings = {false, true};

    for (boolean padded : paddings) {
      for (int sliceOffset : offsets) {
        for (int len : lengths) {
          // Test both tight buffers (sliceOffset + len == buf.length) and padded guard-byte slices
          // (0xFF before and after [sliceOffset, sliceOffset + len)) to catch off-by-one reads.
          byte[] buf = new byte[sliceOffset + len + (padded ? 8 : 0)];
          if (padded) {
            for (int i = 0; i < buf.length; i++) {
              buf[i] = (byte) 0xFF;
            }
          }
          StringBuilder expectedAscii = new StringBuilder(len);
          for (int i = 0; i < len; i++) {
            byte b = (byte) (i == 0 ? 0x00 : (i == len - 1 ? 0x7F : ('a' + (i % 26))));
            buf[sliceOffset + i] = b;
            expectedAscii.append((char) b);
          }
          String expected = expectedAscii.toString();
          assertDecode(expected, MOBILE_PROCESSOR.decodeUtf8(buf, sliceOffset, len));
          assertDecode(expected, SERVER_PROCESSOR.decodeUtf8(buf, sliceOffset, len));
          assertDecode(expected, Utf8.decodeUtf8(buf, sliceOffset, len));
          if (len > 0) {
            assertDecode(expected, Utf8.decodeUtf8Unchecked(buf, sliceOffset, len));
            assertDecode(expected, Utf8.decodeUtf8LenientUnchecked(buf, sliceOffset, len));
            assertDecode(
                expected, MobileProcessor.decodeUtf8UncheckedStatic(buf, sliceOffset, len));
            assertDecode(
                expected, MobileProcessor.decodeUtf8LenientUncheckedStatic(buf, sliceOffset, len));
          }

          if (len == 0) {
            continue;
          }

          // Check representative byte positions (start, 4-byte/tail boundaries, middle, end).
          int[] probePositions = {0, 1, 3, 4, 7, 8, len / 2, len - 2, len - 1};
          int prevPos = -1;
          for (int pos : probePositions) {
            if (pos < 0 || pos >= len || pos == prevPos) {
              continue;
            }
            prevPos = pos;
            byte saved0 = buf[sliceOffset + pos];
            buf[sliceOffset + pos] = nonAsciiBytes[(pos + sliceOffset) % nonAsciiBytes.length];
            assertThrows(
                InvalidProtocolBufferException.class,
                () -> MOBILE_PROCESSOR.decodeUtf8(buf, sliceOffset, len));
            assertThrows(
                InvalidProtocolBufferException.class,
                () -> SERVER_PROCESSOR.decodeUtf8(buf, sliceOffset, len));
            assertThrows(
                InvalidProtocolBufferException.class,
                () -> Utf8.decodeUtf8Unchecked(buf, sliceOffset, len));
            assertThrows(
                InvalidProtocolBufferException.class,
                () -> MobileProcessor.decodeUtf8UncheckedStatic(buf, sliceOffset, len));
            String expectedLenient = new String(buf, sliceOffset, len, UTF_8);
            assertDecode(expectedLenient, Utf8.decodeUtf8LenientUnchecked(buf, sliceOffset, len));
            assertDecode(
                expectedLenient,
                MobileProcessor.decodeUtf8LenientUncheckedStatic(buf, sliceOffset, len));
            buf[sliceOffset + pos] = saved0;

            if (pos + 2 <= len) {
              byte saved1 = buf[sliceOffset + pos + 1];
              buf[sliceOffset + pos] = (byte) 0xC3;
              buf[sliceOffset + pos + 1] = (byte) 0xA9;
              String expectedNonAscii =
                  expected.substring(0, pos) + "\u00e9" + expected.substring(pos + 2);
              assertDecode(expectedNonAscii, MOBILE_PROCESSOR.decodeUtf8(buf, sliceOffset, len));
              assertDecode(expectedNonAscii, SERVER_PROCESSOR.decodeUtf8(buf, sliceOffset, len));
              assertDecode(expectedNonAscii, Utf8.decodeUtf8Unchecked(buf, sliceOffset, len));
              assertDecode(
                  expectedNonAscii, Utf8.decodeUtf8LenientUnchecked(buf, sliceOffset, len));
              assertDecode(
                  expectedNonAscii,
                  MobileProcessor.decodeUtf8LenientUncheckedStatic(buf, sliceOffset, len));
              buf[sliceOffset + pos] = saved0;
              buf[sliceOffset + pos + 1] = saved1;
            }
          }
        }
      }
    }
  }

  public void testStrictAndLenientInvalidUtf8TruncationAndCategories() throws Exception {
    byte[][] truncatedSequences = {
      {(byte) 0xC2},
      {(byte) 0xE2},
      {(byte) 0xE2, (byte) 0x82},
      {(byte) 0xF0},
      {(byte) 0xF0, (byte) 0x9F},
      {(byte) 0xF0, (byte) 0x9F, (byte) 0x98},
    };
    byte[][] invalidCompleteSequences = {
      {(byte) 0xC2, 'x'}, // non-continuation after 2-byte lead
      {(byte) 0xE2, (byte) 0x82, 'x'}, // non-continuation at 3rd byte of 3-byte sequence
      {(byte) 0xF0, (byte) 0x9F, (byte) 0x98, 'x'}, // non-continuation at 4th byte of 4-byte seq
      {(byte) 0xC0, (byte) 0xAF}, // overlong 2-byte
      {(byte) 0xE0, (byte) 0x80, (byte) 0xAF}, // overlong 3-byte
      {(byte) 0xF0, (byte) 0x80, (byte) 0x80, (byte) 0xAF}, // overlong 4-byte
      {(byte) 0xED, (byte) 0xA0, (byte) 0x80}, // UTF-16 high surrogate
      {(byte) 0xED, (byte) 0xBF, (byte) 0xBF}, // UTF-16 low surrogate
      {(byte) 0xF4, (byte) 0x90, (byte) 0x80, (byte) 0x80}, // > U+10FFFF
    };
    int[] prefixLengths = {0, 1, 2, 3, 4, 5, 6, 8, 9, 16};
    for (int prefixLen : prefixLengths) {
      // Actual EOF truncation (no trailing bytes after the truncated sequence).
      for (byte[] seq : truncatedSequences) {
        byte[] eofBuf = new byte[prefixLen + seq.length];
        for (int i = 0; i < prefixLen; i++) {
          eofBuf[i] = (byte) ('A' + (i % 26));
        }
        System.arraycopy(seq, 0, eofBuf, prefixLen, seq.length);
        assertInvalidStrictAndValidLenient(eofBuf, 0, eofBuf.length);

        // Slice truncation with valid continuation bytes right beyond limit at buf[sliceEnd].
        byte[] sliceBuf = new byte[1 + prefixLen + seq.length + 3];
        sliceBuf[0] = (byte) 0xFF;
        System.arraycopy(eofBuf, 0, sliceBuf, 1, eofBuf.length);
        sliceBuf[1 + eofBuf.length] = (byte) 0xA9;
        sliceBuf[1 + eofBuf.length + 1] = (byte) 0xAC;
        sliceBuf[1 + eofBuf.length + 2] = (byte) 0x80;
        assertInvalidStrictAndValidLenient(sliceBuf, 1, prefixLen + seq.length);
      }

      for (byte[] seq : invalidCompleteSequences) {
        byte[] buf = new byte[prefixLen + seq.length + 2];
        for (int i = 0; i < prefixLen; i++) {
          buf[i] = (byte) ('A' + (i % 26));
        }
        System.arraycopy(seq, 0, buf, prefixLen, seq.length);
        buf[prefixLen + seq.length] = 'y';
        buf[prefixLen + seq.length + 1] = 'z';
        assertInvalidStrictAndValidLenient(buf, 0, buf.length);
      }

      // Valid ASCII prefix followed by multi-byte UTF-8 exercises single-pass prefix copy.
      byte[] tail = "caf\u00e9\u20ac\uD83D\uDE00!".getBytes(UTF_8);
      byte[] mixed = new byte[prefixLen + tail.length];
      StringBuilder expected = new StringBuilder();
      for (int i = 0; i < prefixLen; i++) {
        byte b = (byte) ('A' + (i % 26));
        mixed[i] = b;
        expected.append((char) b);
      }
      System.arraycopy(tail, 0, mixed, prefixLen, tail.length);
      expected.append("caf\u00e9\u20ac\uD83D\uDE00!");
      String expectedStr = expected.toString();
      assertDecode(expectedStr, MOBILE_PROCESSOR.decodeUtf8(mixed, 0, mixed.length));
      assertDecode(expectedStr, MobileProcessor.decodeUtf8UncheckedStatic(mixed, 0, mixed.length));
      assertDecode(expectedStr, Utf8.decodeUtf8Unchecked(mixed, 0, mixed.length));
      assertDecode(expectedStr, Utf8.decodeUtf8LenientUnchecked(mixed, 0, mixed.length));
      assertDecode(
          expectedStr, MobileProcessor.decodeUtf8LenientUncheckedStatic(mixed, 0, mixed.length));
    }
  }

  private void assertInvalidStrictAndValidLenient(byte[] buf, int offset, int length) {
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> MobileProcessor.decodeUtf8UncheckedStatic(buf, offset, length));
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> MOBILE_PROCESSOR.decodeUtf8(buf, offset, length));
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> SERVER_PROCESSOR.decodeUtf8(buf, offset, length));
    assertThrows(
        InvalidProtocolBufferException.class, () -> Utf8.decodeUtf8Unchecked(buf, offset, length));
    String expectedLenient = new String(buf, offset, length, UTF_8);
    assertDecode(expectedLenient, Utf8.decodeUtf8LenientUnchecked(buf, offset, length));
    assertDecode(
        expectedLenient, MobileProcessor.decodeUtf8LenientUncheckedStatic(buf, offset, length));
  }

  private void assertInvalid(int... bytesAsInt) throws Exception {
    byte[] bytes = new byte[bytesAsInt.length];
    for (int i = 0; i < bytesAsInt.length; i++) {
      bytes[i] = (byte) bytesAsInt[i];
    }
    assertInvalid(bytes, null);
  }

  // Attempts to decode the byte array in several ways and asserts that it always generates an
  // exception. Allocating a direct ByteBuffer is slow, so the caller can optionally provide a
  // buffer to reuse. If buffer is non-null, it must be a direct-allocated ByteBuffer of the
  // appropriate size.
  private void assertInvalid(byte[] bytes, ByteBuffer buffer) throws Exception {
    try {
      SERVER_PROCESSOR.decodeUtf8(bytes, 0, bytes.length);
      fail();
    } catch (InvalidProtocolBufferException e) {
      // Expected.
    }
    try {
      MOBILE_PROCESSOR.decodeUtf8(bytes, 0, bytes.length);
      fail();
    } catch (InvalidProtocolBufferException e) {
      // Expected.
    }

    if (buffer == null) {
      buffer = ByteBuffer.allocateDirect(bytes.length);
    }
    buffer.put(bytes);
    buffer.flip();
    try {
      SERVER_PROCESSOR.decodeUtf8(buffer, 0, bytes.length);
      fail();
    } catch (InvalidProtocolBufferException e) {
      // Expected.
    }
    try {
      MOBILE_PROCESSOR.decodeUtf8(buffer, 0, bytes.length);
      fail();
    } catch (InvalidProtocolBufferException e) {
      // Expected.
    }
    buffer.clear();
  }

  private void assertInvalidSlice(byte[] bytes, int index, int size) throws Exception {
    try {
      SERVER_PROCESSOR.decodeUtf8(bytes, index, size);
      fail();
    } catch (IndexOutOfBoundsException e) {
      // Expected.
    }
    try {
      MOBILE_PROCESSOR.decodeUtf8(bytes, index, size);
      fail();
    } catch (IndexOutOfBoundsException e) {
      // Expected.
    }

    ByteBuffer direct = ByteBuffer.allocateDirect(bytes.length);
    direct.put(bytes);
    direct.flip();
    try {
      SERVER_PROCESSOR.decodeUtf8(direct, index, size);
      fail();
    } catch (IndexOutOfBoundsException e) {
      // Expected.
    }
    try {
      MOBILE_PROCESSOR.decodeUtf8(direct, index, size);
      fail();
    } catch (IndexOutOfBoundsException e) {
      // Expected.
    }

    ByteBuffer heap = ByteBuffer.allocate(bytes.length);
    heap.put(bytes);
    heap.flip();
    try {
      SERVER_PROCESSOR.decodeUtf8(heap, index, size);
      fail();
    } catch (IndexOutOfBoundsException e) {
      // Expected.
    }
    try {
      MOBILE_PROCESSOR.decodeUtf8(heap, index, size);
      fail();
    } catch (IndexOutOfBoundsException e) {
      // Expected.
    }
  }

  private void assertRoundTrips(String str) throws Exception {
    assertRoundTrips(str, 0, -1);
  }

  private void assertRoundTrips(String str, int index, int size) throws Exception {
    byte[] bytes = str.getBytes(UTF_8);
    if (size == -1) {
      size = bytes.length;
    }
    assertDecode(
        new String(bytes, index, size, UTF_8), SERVER_PROCESSOR.decodeUtf8(bytes, index, size));
    assertDecode(
        new String(bytes, index, size, UTF_8), MOBILE_PROCESSOR.decodeUtf8(bytes, index, size));

    ByteBuffer direct = ByteBuffer.allocateDirect(bytes.length);
    direct.put(bytes);
    direct.flip();
    assertDecode(
        new String(bytes, index, size, UTF_8), SERVER_PROCESSOR.decodeUtf8(direct, index, size));
    assertDecode(
        new String(bytes, index, size, UTF_8), MOBILE_PROCESSOR.decodeUtf8(direct, index, size));

    ByteBuffer heap = ByteBuffer.allocate(bytes.length);
    heap.put(bytes);
    heap.flip();
    assertDecode(
        new String(bytes, index, size, UTF_8), SERVER_PROCESSOR.decodeUtf8(heap, index, size));
    assertDecode(
        new String(bytes, index, size, UTF_8), MOBILE_PROCESSOR.decodeUtf8(heap, index, size));
  }

  private void assertDecode(String expected, String actual) {
    if (!expected.equals(actual)) {
      fail("Failure: Expected (" + codepoints(expected) + ") Actual (" + codepoints(actual) + ")");
    }
  }

  private List<String> codepoints(String str) {
    List<String> codepoints = new ArrayList<String>();
    for (int i = 0; i < str.length(); i++) {
      codepoints.add(Long.toHexString(str.charAt(i)));
    }
    return codepoints;
  }
}
