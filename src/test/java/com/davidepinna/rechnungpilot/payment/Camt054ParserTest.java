package com.davidepinna.rechnungpilot.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Camt054ParserTest {

    @Test
    void parsesCreditEntriesWithReference() {
        String xml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <Document xmlns="urn:iso:std:iso:20022:tech:xsd:camt.054.001.08">
                  <BkToCstmrDbtCdtNtfctn>
                    <Ntfctn>
                      <Ntry>
                        <Amt Ccy="CHF">540.50</Amt>
                        <CdtDbtInd>CRDT</CdtDbtInd>
                        <BookgDt><Dt>2027-01-01</Dt></BookgDt>
                        <AcctSvcrRef>BANK-REF-1</AcctSvcrRef>
                        <NtryDtls><TxDtls><RmtInf><Strd>
                          <CdtrRefInf>
                            <Ref>000000000000000001202600022</Ref>
                          </CdtrRefInf>
                        </Strd></RmtInf></TxDtls></NtryDtls>
                      </Ntry>
                      <Ntry>
                        <Amt Ccy="CHF">10.00</Amt>
                        <CdtDbtInd>DBIT</CdtDbtInd>
                      </Ntry>
                    </Ntfctn>
                  </BkToCstmrDbtCdtNtfctn>
                </Document>
                """;

        var entries = Camt054Parser.parse(xml.getBytes(StandardCharsets.UTF_8));

        assertEquals(1, entries.size());
        assertEquals(new BigDecimal("540.50"), entries.get(0).amount());
        assertEquals("CHF", entries.get(0).currency());
        assertEquals("000000000000000001202600022",
                entries.get(0).reference());
        assertEquals("BANK-REF-1", entries.get(0).bankReference());
    }
}