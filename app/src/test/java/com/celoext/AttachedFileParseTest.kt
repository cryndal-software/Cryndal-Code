package com.celoext

import com.celoext.data.Attachments
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AttachedFileParseTest {
    @Test fun parsesInlineImageNote() {
        val note = "<attached-file path=\"/root/uploads/photo.png\" name=\"photo.png\" mime=\"image/png\" size=\"1234\" inline=\"true\"/>\nSaved."
        val f = Attachments.parseAttachedFile(note)!!
        assertEquals("photo.png", f.name)
        assertEquals("/root/uploads/photo.png", f.path)
        assertEquals("image/png", f.mime)
        assertTrue(f.inline)
    }

    @Test fun parsesSavedFileWithoutInlineFlag() {
        val note = "<attached-file path=\"/root/uploads/doc.pdf\" name=\"doc.pdf\" mime=\"application/pdf\" size=\"99\"/>\nSaved."
        val f = Attachments.parseAttachedFile(note)!!
        assertEquals("doc.pdf", f.name)
        assertEquals("/root/uploads/doc.pdf", f.path)
        assertFalse(f.inline)
    }

    @Test fun unescapesAttributeEntities() {
        val note = "<attached-file path=\"/root/uploads/a&amp;b.png\" name=\"a&quot;b.png\" mime=\"image/png\" size=\"1\"/>"
        val f = Attachments.parseAttachedFile(note)!!
        assertEquals("/root/uploads/a&b.png", f.path)
        assertEquals("a\"b.png", f.name)
    }

    @Test fun ignoresOrdinaryText() {
        assertNull(Attachments.parseAttachedFile("The user attached a file."))
        assertNull(Attachments.parseAttachedFile("<other name=\"x\"/>"))
    }
}
