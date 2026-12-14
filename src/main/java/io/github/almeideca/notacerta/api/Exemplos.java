package io.github.almeideca.notacerta.api;

/** XML usado como exemplo pronto no Swagger. É o mesmo de exemplos/nfe-com-erros.xml. */
final class Exemplos {

    private Exemplos() {
    }

    static final String NFE_COM_ERROS = """
<NFe xmlns="http://www.portalfiscal.inf.br/nfe">
  <infNFe Id="NFe35261211222333000181550010000012351123456782" versao="4.00">
    <ide>
      <cUF>35</cUF>
      <natOp>Venda de mercadoria</natOp>
      <mod>55</mod>
      <serie>1</serie>
      <nNF>1235</nNF>
      <dhEmi>2026-12-14T10:30:00-03:00</dhEmi>
      <tpNF>1</tpNF>
      <idDest>1</idDest>
      <tpAmb>2</tpAmb>
    </ide>
    <emit>
      <CNPJ>11222333000181</CNPJ>
      <xNome>Loja Exemplo Informatica Ltda</xNome>
      <enderEmit>
        <xMun>Guarulhos</xMun>
        <UF>SP</UF>
      </enderEmit>
      <IE>123456789110</IE>
      <CRT>3</CRT>
    </emit>
    <dest>
      <CNPJ>11444777000161</CNPJ>
      <xNome>Distribuidora Exemplo Rio Ltda</xNome>
      <enderDest>
        <UF>RJ</UF>
      </enderDest>
    </dest>
    <det nItem="1">
      <prod>
        <cProd>001</cProd>
        <xProd>Monitor 24 polegadas</xProd>
        <NCM>84713012</NCM>
        <CFOP>5102</CFOP>
        <uCom>UN</uCom>
        <qCom>1.0000</qCom>
        <vUnCom>900.00</vUnCom>
        <vProd>900.00</vProd>
      </prod>
      <imposto>
        <ICMS>
          <ICMS00>
            <orig>0</orig>
            <CST>00</CST>
            <modBC>3</modBC>
            <vBC>900.00</vBC>
            <pICMS>12.00</pICMS>
            <vICMS>108.00</vICMS>
          </ICMS00>
        </ICMS>
        <IPI>
          <cEnq>999</cEnq>
          <IPITrib>
            <CST>50</CST>
            <vBC>900.00</vBC>
            <pIPI>5.00</pIPI>
            <vIPI>40.00</vIPI>
          </IPITrib>
        </IPI>
      </imposto>
    </det>
    <det nItem="2">
      <prod>
        <cProd>002</cProd>
        <xProd>Cabo HDMI</xProd>
        <NCM>84713012</NCM>
        <CFOP>5102</CFOP>
        <uCom>UN</uCom>
        <qCom>1.0000</qCom>
        <vUnCom>100.00</vUnCom>
        <vProd>100.00</vProd>
      </prod>
      <imposto>
        <ICMS>
          <ICMS00>
            <orig>0</orig>
            <CST>00</CST>
            <modBC>3</modBC>
            <vBC>100.00</vBC>
            <pICMS>12.00</pICMS>
            <vICMS>18.00</vICMS>
          </ICMS00>
        </ICMS>
        <IPI>
          <cEnq>999</cEnq>
          <IPINT>
            <CST>53</CST>
          </IPINT>
        </IPI>
      </imposto>
    </det>
    <det nItem="3">
      <prod>
        <cProd>003</cProd>
        <xProd>Suporte de monitor</xProd>
        <NCM>84713012</NCM>
        <CFOP>6102</CFOP>
        <uCom>UN</uCom>
        <qCom>1.0000</qCom>
        <vUnCom>200.00</vUnCom>
        <vProd>200.00</vProd>
      </prod>
      <imposto>
        <ICMS>
          <ICMS99>
            <orig>0</orig>
            <CST>99</CST>
            <modBC>3</modBC>
            <vBC>200.00</vBC>
            <pICMS>12.00</pICMS>
            <vICMS>24.00</vICMS>
          </ICMS99>
        </ICMS>
      </imposto>
    </det>
    <total>
      <ICMSTot>
        <vBC>1200.00</vBC>
        <vICMS>150.00</vICMS>
        <vProd>1250.00</vProd>
        <vIPI>40.00</vIPI>
        <vNF>1290.00</vNF>
      </ICMSTot>
    </total>
  </infNFe>
</NFe>
""";
}
