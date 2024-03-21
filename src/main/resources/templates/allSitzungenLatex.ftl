\documentclass{article}
\usepackage[utf8]{inputenc}
\usepackage[T1]{fontenc}
\DeclareUnicodeCharacter{202F}{ }
\DeclareUnicodeCharacter{2003}{ }
\DeclareUnicodeCharacter{02BC}{'}
\DeclareUnicodeCharacter{0308}{ }
\usepackage{geometry}
\usepackage{xcolor}
\usepackage[ngerman]{babel}
\usepackage{sectsty}

\geometry{
left=2cm,
right=2cm,
top=2cm,
bottom=2cm,
}

\title{Alle Sitzungen Export \\ \vspace{10pt} \large - Dies ist nur ein Auflistung der Sitzungseigenschaften, da
das inkludieren von Reden den Rahmen des Exporst sprengt und zu große tex.Dateien verursacht. \vspace{10pt}}
\sectionfont{\fontsize{12}{15}\selectfont} % Adjust the size here as needed

\begin{document}

\maketitle

<#list sitzungen as sitzung>
    \section{Sitzung ${sitzung.iSitzungsnummer!"N/A"} aus Wahlperiode ${sitzung.iWahlperiode!"N/A"}}
    \begin{itemize}
    \item Sitzungsnummer: ${sitzung.iSitzungsnummer!"N/A"}
    \item Wahlperiode: ${sitzung.iWahlperiode!"N/A"}
    \item Datum: ${sitzung.pDate!"N/A"}
    \item Sitzung Start: ${sitzung.pSitzungStart!"N/A"}
    \item Sitzung Ende: ${sitzung.pSitzungEnde!"N/A"}
    \item Tagesordnungspunkte: ${sitzung.pTagesordnungenStringList?join(", ")!"N/A"}
    \end{itemize}
</#list>

\end{document}
