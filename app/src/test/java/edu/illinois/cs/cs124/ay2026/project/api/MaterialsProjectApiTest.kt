package edu.illinois.cs.cs124.ay2026.project.api

import edu.illinois.cs.cs124.ay2026.project.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MaterialsProjectApiTest {

    // Use null client — tests call parseResponse() directly, never touching HTTP
    private val api = MaterialsProjectApi(null, "test-key")

    private fun parse(json: String) = api.parseResponse(json)

    // ---- basic parsing ----

    @Test
    fun parsesBasicEntry() {
        val json = """{"data":[{"material_id":"mp-1234","formula_pretty":"Fe2O3","energy_above_hull":0.025}]}"""
        val results = parse(json)
        assertEquals(1, results.size)
        val r = results[0]
        assertEquals("mp_mp-1234", r.id)
        assertEquals("Fe2O3", r.title)
        assertEquals("", r.authors)
        assertEquals("", r.publicationDate)
        assertEquals(SearchResult.Source.MATERIALS_PROJECT, r.source)
    }

    @Test
    fun urlContainsMaterialId() {
        val json = """{"data":[{"material_id":"mp-5678","formula_pretty":"Al"}]}"""
        assertTrue(parse(json)[0].url.contains("mp-5678"))
    }

    @Test
    fun idPrefixedWithMp() {
        val json = """{"data":[{"material_id":"mp-999","formula_pretty":"Au"}]}"""
        assertEquals("mp_mp-999", parse(json)[0].id)
    }

    @Test
    fun formulaUsedAsTitle() {
        val json = """{"data":[{"material_id":"mp-1","formula_pretty":"Li2O"}]}"""
        assertEquals("Li2O", parse(json)[0].title)
    }

    // ---- energy_above_hull field ----

    @Test
    fun abstractIncludesFormulaAndMaterialId() {
        val json = """{"data":[{"material_id":"mp-1","formula_pretty":"Fe2O3","energy_above_hull":0.025}]}"""
        val abstract = parse(json)[0].abstractText
        assertTrue(abstract.contains("Fe2O3"))
        assertTrue(abstract.contains("mp-1"))
    }

    @Test
    fun abstractIncludesEnergyWhenPresent() {
        val json = """{"data":[{"material_id":"mp-1","formula_pretty":"Fe","energy_above_hull":0.100}]}"""
        val abstract = parse(json)[0].abstractText
        assertTrue(abstract.contains("energy above hull"))
        assertTrue(abstract.contains("0.100"))
    }

    @Test
    fun abstractOmitsEnergyWhenNull() {
        val json = """{"data":[{"material_id":"mp-2","formula_pretty":"Cu","energy_above_hull":null}]}"""
        assertFalse(parse(json)[0].abstractText.contains("energy above hull"))
    }

    @Test
    fun abstractOmitsEnergyWhenKeyMissing() {
        val json = """{"data":[{"material_id":"mp-3","formula_pretty":"Si"}]}"""
        assertFalse(parse(json)[0].abstractText.contains("energy above hull"))
    }

    // ---- edge cases ----

    @Test
    fun missingDataKeyReturnsEmptyList() {
        val json = """{"meta":{"total":0}}"""
        assertEquals(emptyList<SearchResult>(), parse(json))
    }

    @Test
    fun emptyDataArrayReturnsEmptyList() {
        assertEquals(emptyList<SearchResult>(), parse("""{"data":[]}"""))
    }

    @Test
    fun multipleEntriesParsedCorrectly() {
        val json = """{"data":[
            {"material_id":"mp-1","formula_pretty":"Fe"},
            {"material_id":"mp-2","formula_pretty":"Cu"},
            {"material_id":"mp-3","formula_pretty":"Si"}
        ]}"""
        assertEquals(3, parse(json).size)
    }

    @Test
    fun missingMaterialIdDefaultsToEmptyString() {
        val json = """{"data":[{"formula_pretty":"Fe"}]}"""
        assertEquals("mp_", parse(json)[0].id)
    }

    @Test
    fun zeroEnergyIsIncludedInAbstract() {
        val json = """{"data":[{"material_id":"mp-1","formula_pretty":"Fe","energy_above_hull":0.0}]}"""
        assertTrue(parse(json)[0].abstractText.contains("energy above hull"))
    }
}
