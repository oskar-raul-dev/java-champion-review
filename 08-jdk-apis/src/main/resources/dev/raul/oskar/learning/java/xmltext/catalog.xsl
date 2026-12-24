<?xml version="1.0" encoding="UTF-8"?>
<!-- De XML a HTML: reglas que dicen qué escribir al encontrar cada elemento. -->
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" indent="no"/>
    <xsl:template match="/catalog">
        <ul>
            <xsl:apply-templates select="product">
                <xsl:sort select="price" data-type="number"/>
            </xsl:apply-templates>
        </ul>
    </xsl:template>
    <xsl:template match="product">
        <li><xsl:value-of select="name"/>: <xsl:value-of select="price"/></li>
    </xsl:template>
</xsl:stylesheet>
