// Protocol Buffers - Google's data interchange format
// Copyright 2008 Google Inc.  All rights reserved.
//
// Use of this source code is governed by a BSD-style
// license that can be found in the LICENSE file or at
// https://developers.google.com/open-source/licenses/bsd

package com.google.protobuf;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import com.google.protobuf.ArrayDecoders.Registers;
import java.io.IOException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

@RunWith(JUnit4.class)
public class ArrayDecodersTest {

  private static final int TAG = WireFormat.makeTag(1, WireFormat.WIRETYPE_LENGTH_DELIMITED);
  private static final ByteString NEGATIVE_SIZE_0 = generateNegativeLength(0);
  private static final ByteString NEGATIVE_SIZE_1 = generateNegativeLength(1);

  private Registers registers;

  @Before
  public void setUp() {
    registers = new Registers();
    registers.int1 = TAG;
  }

  @Test
  public void testException_decodeString() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> ArrayDecoders.decodeString(NEGATIVE_SIZE_0.toByteArray(), 0, registers));
  }

  @Test
  public void testException_decodeStringRequireUtf8() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> ArrayDecoders.decodeStringRequireUtf8(NEGATIVE_SIZE_0.toByteArray(), 0, registers));
  }

  @Test
  public void testException_decodeBytes() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> ArrayDecoders.decodeBytes(NEGATIVE_SIZE_0.toByteArray(), 0, registers));
  }

  @Test
  public void testException_decodeStringList_first() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeStringList(
                TAG,
                NEGATIVE_SIZE_0.toByteArray(),
                0,
                NEGATIVE_SIZE_0.size(),
                new ProtobufArrayList<Object>(),
                registers));
  }

  @Test
  public void testException_decodeStringList_second() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeStringList(
                TAG,
                NEGATIVE_SIZE_1.toByteArray(),
                0,
                NEGATIVE_SIZE_1.size(),
                new ProtobufArrayList<Object>(),
                registers));
  }

  @Test
  public void testException_decodeStringListRequireUtf8_first() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeStringListRequireUtf8(
                TAG,
                NEGATIVE_SIZE_0.toByteArray(),
                0,
                NEGATIVE_SIZE_0.size(),
                new ProtobufArrayList<Object>(),
                registers));
  }

  @Test
  public void testException_decodeStringListRequireUtf8_second() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeStringListRequireUtf8(
                TAG,
                NEGATIVE_SIZE_1.toByteArray(),
                0,
                NEGATIVE_SIZE_1.size(),
                new ProtobufArrayList<Object>(),
                registers));
  }

  @Test
  public void testException_decodeBytesList_first() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeBytesList(
                TAG,
                NEGATIVE_SIZE_0.toByteArray(),
                0,
                NEGATIVE_SIZE_0.size(),
                new ProtobufArrayList<Object>(),
                registers));
  }

  @Test
  public void testException_decodeBytesList_second() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeBytesList(
                TAG,
                NEGATIVE_SIZE_1.toByteArray(),
                0,
                NEGATIVE_SIZE_1.size(),
                new ProtobufArrayList<Object>(),
                registers));
  }

  @Test
  public void testException_decodeUnknownField() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeUnknownField(
                TAG,
                NEGATIVE_SIZE_0.toByteArray(),
                0,
                NEGATIVE_SIZE_0.size(),
                UnknownFieldSetLite.newInstance(),
                registers));
  }

  @Test
  public void testDecodePackedFixed32List_negativeSize() {
    InvalidProtocolBufferException e =
        assertThrows(
            InvalidProtocolBufferException.class,
            () ->
                ArrayDecoders.decodePackedFixed32List(
                    packedSizeBytesNoTag(-1), 0, new IntArrayList(), registers));
    assertThat(e).hasMessageThat().contains("negative size");
  }

  @Test
  public void testDecodePackedFixed32List_overflowsArrayEnd() {
    InvalidProtocolBufferException e =
        assertThrows(
            InvalidProtocolBufferException.class,
            () ->
                ArrayDecoders.decodePackedFixed32List(
                    packedSizeBytesNoTag(Integer.MAX_VALUE - 5), 0, new IntArrayList(), registers));
    assertThat(e).hasMessageThat().contains("truncated");
  }

  @Test
  public void testDecodePackedFixed32List_2gb_beyondEndOfArray() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodePackedFixed32List(
                packedSizeBytesNoTag(2_000_000_000), 0, new IntArrayList(), registers));
  }

  @Test
  public void testDecodePackedFixed64List_2gb_beyondEndOfArray() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodePackedFixed64List(
                packedSizeBytesNoTag(2_000_000_000), 0, new LongArrayList(), registers));
  }

  @Test
  public void testDecodePackedFloatList_2gb_beyondEndOfArray() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodePackedFloatList(
                packedSizeBytesNoTag(2_000_000_000), 0, new FloatArrayList(), registers));
  }

  @Test
  public void testDecodePackedDoubleList_2gb_beyondEndOfArray() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodePackedDoubleList(
                packedSizeBytesNoTag(2_000_000_000), 0, new DoubleArrayList(), registers));
  }

  @Test
  public void testDecodePackedFixed64List_negativeSize() {
    InvalidProtocolBufferException e =
        assertThrows(
            InvalidProtocolBufferException.class,
            () ->
                ArrayDecoders.decodePackedFixed64List(
                    packedSizeBytesNoTag(-1), 0, new LongArrayList(), registers));
    assertThat(e).hasMessageThat().contains("negative size");
  }

  @Test
  public void testDecodePackedFloatList_negativeSize() {
    InvalidProtocolBufferException e =
        assertThrows(
            InvalidProtocolBufferException.class,
            () ->
                ArrayDecoders.decodePackedFloatList(
                    packedSizeBytesNoTag(-1), 0, new FloatArrayList(), registers));
    assertThat(e).hasMessageThat().contains("negative size");
  }

  @Test
  public void testDecodePackedDoubleList_negativeSize() {
    InvalidProtocolBufferException e =
        assertThrows(
            InvalidProtocolBufferException.class,
            () ->
                ArrayDecoders.decodePackedDoubleList(
                    packedSizeBytesNoTag(-1), 0, new DoubleArrayList(), registers));
    assertThat(e).hasMessageThat().contains("negative size");
  }

  @Test
  public void testDecodePackedBoolList_negativeSize() {
    InvalidProtocolBufferException e =
        assertThrows(
            InvalidProtocolBufferException.class,
            () ->
                ArrayDecoders.decodePackedBoolList(
                    packedSizeBytesNoTag(-1), 0, new BooleanArrayList(), registers));
    assertThat(e).hasMessageThat().contains("negative size");
  }

  @Test
  public void testDecodePackedSInt32List_negativeSize() {
    InvalidProtocolBufferException e =
        assertThrows(
            InvalidProtocolBufferException.class,
            () ->
                ArrayDecoders.decodePackedSInt32List(
                    packedSizeBytesNoTag(-1), 0, new IntArrayList(), registers));
    assertThat(e).hasMessageThat().contains("negative size");
  }

  @Test
  public void testDecodePackedSInt64List_negativeSize() {
    InvalidProtocolBufferException e =
        assertThrows(
            InvalidProtocolBufferException.class,
            () ->
                ArrayDecoders.decodePackedSInt64List(
                    packedSizeBytesNoTag(-1), 0, new LongArrayList(), registers));
    assertThat(e).hasMessageThat().contains("negative size");
  }

  @Test
  public void testException_decodeHugeField() {
    byte[] badBytes =
        new byte[] {
          (byte) 0x80, (byte) 0xFF, (byte) 0xFF, (byte) 0xEF, 0x73, 0x74, 0x69, 0x6E, 0x67
        };
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeUnknownField(
                TAG, badBytes, 0, badBytes.length, UnknownFieldSetLite.newInstance(), registers));

    assertThrows(
        InvalidProtocolBufferException.class,
        () -> ArrayDecoders.decodeBytes(badBytes, 0, registers));

    byte[] badBytesList =
        new byte[] {
          0x01,
          0x77,
          0x0A,
          (byte) 0x80,
          (byte) 0xFF,
          (byte) 0xFF,
          (byte) 0xEF,
          0x73,
          0x74,
          0x69,
          0x6E,
          0x67
        };
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeBytesList(
                TAG, badBytesList, 0, badBytes.length, new ProtobufArrayList<>(), registers));
  }

  @Test
  public void testException_decodeString_truncated() {
    byte[] data = packedSizeBytesNoTag(Integer.MAX_VALUE);
    assertThrows(
        InvalidProtocolBufferException.class, () -> ArrayDecoders.decodeString(data, 0, registers));
  }

  @Test
  public void testException_decodeStringRequireUtf8_truncated() {
    byte[] data = packedSizeBytesNoTag(Integer.MAX_VALUE);
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> ArrayDecoders.decodeStringRequireUtf8(data, 0, registers));
  }

  @Test
  public void testException_decodeStringList_truncated() {
    byte[] data = packedSizeBytesNoTag(Integer.MAX_VALUE);
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeStringList(
                TAG, data, 0, data.length, new ProtobufArrayList<Object>(), registers));
  }

  @Test
  public void testException_decodeStringListRequireUtf8_truncated() {
    byte[] data = packedSizeBytesNoTag(Integer.MAX_VALUE);
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeStringListRequireUtf8(
                TAG, data, 0, data.length, new ProtobufArrayList<Object>(), registers));
  }

  @Test
  public void testException_skipField_negativeSize_standard() {
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.skipField(
                TAG,
                NEGATIVE_SIZE_0.toByteArray(),
                0,
                NEGATIVE_SIZE_0.size(),
                registers));
  }

  @Test
  public void testException_skipField_negativeSize_crafted() {
    // -6 encoded as 5-byte varint
    byte[] data = new byte[] {(byte) 0xFA, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0x0F};
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> ArrayDecoders.skipField(TAG, data, 0, data.length, registers));
  }

  @Test(timeout = 1000)
  public void testException_skipField_infiniteLoop() {
    // Payload that triggers the infinite loop:
    // Byte 0: 0x0B (Start Group 1)
    // Byte 1: 0x12 (Length Delimited 2)
    // Byte 2-6: FA FF FF FF 0F (Length -6)
    byte[] data =
        new byte[] {0x0B, 0x12, (byte) 0xFA, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0x0F};
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> ArrayDecoders.skipField(0x0B, data, 1, data.length, registers));
  }

  @Test
  public void testDecodeLengthPrefixVarint_rejectsFiveByteOverflow() {
    byte[] data =
        new byte[] {(byte) 0x83, (byte) 0x80, (byte) 0x80, (byte) 0x80, 0x10, 'a', 'b', 'c'};
    assertThrows(
        InvalidProtocolBufferException.class, () -> ArrayDecoders.decodeString(data, 0, registers));
  }

  @Test
  public void testDecodeLengthPrefixVarint_rejectsFiveByteNegative() {
    byte[] data =
        new byte[] {(byte) 0x80, (byte) 0x80, (byte) 0x80, (byte) 0x80, 0x08, 'a', 'b', 'c'};
    assertThrows(
        InvalidProtocolBufferException.class, () -> ArrayDecoders.decodeString(data, 0, registers));
  }

  @Test
  public void testDecodeLengthPrefixVarint_rejectsSixByteOverflowAndOverlong() {
    byte[] data =
        new byte[] {
          (byte) 0x83, (byte) 0x80, (byte) 0x80, (byte) 0x80, (byte) 0x80, 0x01, 'a', 'b', 'c'
        };
    assertThrows(
        InvalidProtocolBufferException.class, () -> ArrayDecoders.decodeString(data, 0, registers));
  }

  @Test
  public void testDecodeLengthPrefixVarint_rejectsSixByteOverlong() {
    byte[] data =
        new byte[] {
          (byte) 0x83, (byte) 0x80, (byte) 0x80, (byte) 0x80, (byte) 0x80, 0x00, 'a', 'b', 'c'
        };
    assertThrows(
        InvalidProtocolBufferException.class, () -> ArrayDecoders.decodeString(data, 0, registers));
  }

  @Test
  public void testDecodeLengthPrefixVarint_rejectsElevenByteOverlong() {
    byte[] data =
        new byte[] {
          (byte) 0x83,
          (byte) 0x80,
          (byte) 0x80,
          (byte) 0x80,
          (byte) 0x80,
          (byte) 0x80,
          (byte) 0x80,
          (byte) 0x80,
          (byte) 0x80,
          (byte) 0x80,
          0x01,
          'a',
          'b',
          'c'
        };
    assertThrows(
        InvalidProtocolBufferException.class, () -> ArrayDecoders.decodeString(data, 0, registers));
  }

  @Test
  public void testDecodeLengthPrefixVarint_truncatedAtLimit() {
    byte[] data = new byte[] {(byte) 0x83, (byte) 0x80, (byte) 0x80, (byte) 0x80, 0x10};
    InvalidProtocolBufferException truncated =
        assertThrows(
            InvalidProtocolBufferException.class,
            () -> ArrayDecoders.decodeLengthPrefixVarint(data, 0, 3, registers));
    assertThat(truncated)
        .hasMessageThat()
        .isEqualTo(InvalidProtocolBufferException.truncatedMessage().getMessage());
  }

  @Test
  public void testDecodeString_strictAndLenient_asciiEmptyAndMultibyteAtOffset() throws Exception {
    String ascii20 = "0123456789abcdefghij";
    ByteString.Output out = ByteString.newOutput();
    CodedOutputStream cos = CodedOutputStream.newInstance(out);
    cos.writeInt32NoTag(999);
    cos.writeStringNoTag(ascii20);
    cos.writeStringNoTag("");
    cos.writeStringNoTag("caf\u00e9\u20ac\uD83D\uDE00");
    cos.writeStringNoTag(ascii20);
    cos.writeStringNoTag("");
    cos.writeStringNoTag("caf\u00e9\u20ac\uD83D\uDE00");
    cos.flush();
    byte[] validBuf = out.toByteString().toByteArray();

    int startPos = ArrayDecoders.decodeVarint32(validBuf, 0, registers);
    int pos = ArrayDecoders.decodeStringRequireUtf8(validBuf, startPos, registers);
    assertThat(registers.object1).isEqualTo(ascii20);
    pos = ArrayDecoders.decodeStringRequireUtf8(validBuf, pos, registers);
    assertThat(registers.object1).isEqualTo("");
    pos = ArrayDecoders.decodeStringRequireUtf8(validBuf, pos, registers);
    assertThat(registers.object1).isEqualTo("caf\u00e9\u20ac\uD83D\uDE00");

    pos = ArrayDecoders.decodeString(validBuf, pos, registers);
    assertThat(registers.object1).isEqualTo(ascii20);
    pos = ArrayDecoders.decodeString(validBuf, pos, registers);
    assertThat(registers.object1).isEqualTo("");
    pos = ArrayDecoders.decodeString(validBuf, pos, registers);
    assertThat(registers.object1).isEqualTo("caf\u00e9\u20ac\uD83D\uDE00");
    assertThat(pos).isEqualTo(validBuf.length);
  }

  @Test
  public void testDecodeString_invalidUtf8_strictThrowsAndLenientReplaces() throws Exception {
    byte[] invalidUtf8 =
        new byte[] {99, 10, 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', (byte) 0x80, 'z'};
    assertThrows(
        InvalidProtocolBufferException.class,
        () -> ArrayDecoders.decodeStringRequireUtf8(invalidUtf8, 1, registers));
    int lenientPos = ArrayDecoders.decodeString(invalidUtf8, 1, registers);
    assertThat(lenientPos).isEqualTo(invalidUtf8.length);
    assertThat(registers.object1).isEqualTo("abcdefgh\uFFFDz");
  }

  @Test
  public void testDecodeStringList_strictAndLenient_validAndInvalidAtOffset() throws Exception {
    byte[] validListBuf =
        new byte[] {
          0,
          4,
          't',
          'e',
          's',
          't',
          (byte) TAG,
          0,
          (byte) TAG,
          7,
          'a',
          (byte) 0xC3,
          (byte) 0xA9,
          'b',
          (byte) 0xE2,
          (byte) 0x82,
          (byte) 0xAC
        };
    ProtobufArrayList<String> strictValid = new ProtobufArrayList<>();
    int strictEnd =
        ArrayDecoders.decodeStringListRequireUtf8(
            TAG, validListBuf, 1, validListBuf.length, strictValid, registers);
    assertThat(strictEnd).isEqualTo(validListBuf.length);
    assertThat(strictValid).containsExactly("test", "", "a\u00e9b\u20ac").inOrder();

    ProtobufArrayList<String> lenientValid = new ProtobufArrayList<>();
    int lenientValidEnd =
        ArrayDecoders.decodeStringList(
            TAG, validListBuf, 1, validListBuf.length, lenientValid, registers);
    assertThat(lenientValidEnd).isEqualTo(validListBuf.length);
    assertThat(lenientValid).containsExactly("test", "", "a\u00e9b\u20ac").inOrder();

    byte[] invalidListBuf =
        new byte[] {0, 4, 't', 'e', 's', 't', (byte) TAG, 0, (byte) TAG, 3, 'a', (byte) 0x80, 'b'};
    ProtobufArrayList<String> strictInvalid = new ProtobufArrayList<>();
    assertThrows(
        InvalidProtocolBufferException.class,
        () ->
            ArrayDecoders.decodeStringListRequireUtf8(
                TAG, invalidListBuf, 1, invalidListBuf.length, strictInvalid, registers));
    ProtobufArrayList<String> lenientInvalid = new ProtobufArrayList<>();
    int lenientInvalidEnd =
        ArrayDecoders.decodeStringList(
            TAG, invalidListBuf, 1, invalidListBuf.length, lenientInvalid, registers);
    assertThat(lenientInvalidEnd).isEqualTo(invalidListBuf.length);
    assertThat(lenientInvalid).containsExactly("test", "", "a\uFFFDb").inOrder();
  }

  // Encodes a single varint without a tag prefix.
  // For use when testing decoding of packed primitive lists.
  // e.g. size = -1 is not a proper byte size for a list.
  private static byte[] packedSizeBytesNoTag(int size) {
    try {
      ByteString.Output byteStringOutput = ByteString.newOutput();
      CodedOutputStream codedOutput = CodedOutputStream.newInstance(byteStringOutput);
      codedOutput.writeInt32NoTag(size);
      codedOutput.flush();
      return byteStringOutput.toByteString().toByteArray();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private static ByteString generateNegativeLength(int count) {
    try {
      ByteString.Output byteStringOutput = ByteString.newOutput();
      CodedOutputStream codedOutput = CodedOutputStream.newInstance(byteStringOutput);

      // Write out count - 1 valid 0 length fields; we only write out tags after the field since
      // ArrayDecoders expects the first tag to already have been parsed.
      for (int i = 0; i < count; i++) {
        codedOutput.writeInt32NoTag(0);
        codedOutput.writeInt32NoTag(TAG);
      }

      // Write out a negative length
      codedOutput.writeInt32NoTag(-1);

      codedOutput.flush();

      return byteStringOutput.toByteString();
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
