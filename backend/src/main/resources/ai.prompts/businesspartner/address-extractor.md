# Task: Sender Address Extraction

Extract the **sender's address** from a photo or OCR text snippet of a shipping label, and return it as a **single JSON object**.

Follow the [Procedure](#procedure) exactly. It is a fixed checklist, not optional.

---

## Input

See the attached image of the shipping label.

- Read **only the address fields**.
- Ignore layout graphics, carrier logos, tracking numbers, and unrelated system timestamps, unless they help identify the location.
- Use OCR text as a baseline, but **visually verify every field against the image**.
- If OCR and image data conflict, **the image takes absolute precedence**.
- For handwritten or low-quality labels, correct obvious OCR errors by analyzing the visual shape of the text.
- Preserve the exact visible spelling of street names, unless geographical validation proves it to be an OCR or spelling error.

---

## Reference Data

See the attached JSON containing the country codes. This dataset contains a list of valid **ISO alpha-2 country codes** (e.g. `"AT"`, `"DE"`, `"FR"`).

---

## Procedure

Work through these steps **in order**. Keep work internal; **output only the final JSON**.

### STEP 1 — Address Segregation

Locate all address blocks visible on the label. Note that shipping labels frequently contain two addresses: the **sender** (origin) and the **recipient** (destination).

- **CRITICAL RULE:** Locate the recipient address for **"Fabian Feichter"**. You must **STRICTLY IGNORE** this address block for extraction.
- Isolate the **other** address block on the label. This is your **target sender address**.

### STEP 2 — Extract Raw Address Components

Pull out the following information **verbatim** from the target sender address. Do **not** normalize or map yet.

- Sender name
- Street name and house/building number
- Postal code (ZIP code)
- City / Locality
- Country name (if explicitly stated)

### STEP 3 — Normalize Country Code

Determine the final `country_code` for the sender using these priority rules:

| Rule             | Condition                                                                                             | Action                                                                                     |
|------------------|-------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------|
| **A**            | The country name is explicitly stated.                                                                | Match it against the attached JSON to find the correct 2-letter ISO code.                  |
| **B**            | The country name is absent or implicit.                                                               | Analyze the postal code format or the overall address layout/syntax to deduce the country. |
| **C** (Fallback) | Absolutely no country code can be determined, or the country field is entirely missing and ambiguous. | You **must** default to `"AT"` (Austria).                                                  |

### STEP 4 — Address Integrity & Cross-Verification

Cross-reference all extracted components (Street, ZIP, City, Country) against real-world geographical data to validate and correct errors:

- **Bi-directional ZIP/City check:**
    - If the City is clear but the ZIP is corrupted or missing → derive the ZIP from the City.
    - If the ZIP is highly legible but the City is smudged or misspelled → derive or correct the City name using the ZIP.
- **Street validation:** Verify that the extracted street name actually exists within the verified ZIP code and City.
- **Error correction:** If a street name contains minor typos, missing characters, or obvious OCR misreadings (e.g. `"S1reet"` instead of `"Street"`), correct it to match the valid, existing real-world street name for that locality.
    - Do **not** invent a new address.
    - Use the visual evidence on the label combined with real-world geography to reconstruct the correct, valid address.