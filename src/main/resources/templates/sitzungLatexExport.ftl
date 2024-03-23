\documentclass{article}
\usepackage[utf8]{inputenc}
\usepackage[T1]{fontenc}
\DeclareUnicodeCharacter{202F}{ }
\DeclareUnicodeCharacter{2003}{ }
\DeclareUnicodeCharacter{02BC}{'}
\DeclareUnicodeCharacter{0308}{ }
\usepackage{hyperref}
\usepackage{geometry}
\usepackage[draft]{graphicx}
\usepackage{xcolor}
\usepackage[ngerman]{babel}


\geometry{
left=2cm,
right=2cm,
top=2cm,
bottom=2cm,
}

\title{Sitzung Report ${iSitzungsnummer} aus Wahlperiode ${iWahlperiode}}
\date{<#if pDate??>${pDate?string("yyyy-MM-dd")}<#else>Not Available</#if>}

\begin{document}

\maketitle

\section*{Sitzung Details}
\begin{itemize}
\item Sitzungsnummer: <#if iSitzungsnummer??>${iSitzungsnummer}<#else>N/A</#if>
\item Wahlperiode: <#if iWahlperiode??>${iWahlperiode}<#else>N/A</#if>
\item Sitzung Start: <#if pDate??>${pDate?string("yyyy-MM-dd")}<#else>N/A</#if>
\item Sitzung Start: <#if pSitzungStart??>${pSitzungStart}<#else>N/A</#if>
\item Sitzung Ende: <#if pSitzungEnde??>${pSitzungEnde}<#else>N/A</#if>
\end{itemize}

\tableofcontents
\newpage


\newpage
<#list tagesordnungen as tagesordnung>
    \section{${tagesordnung.eintrag}}
    <#list tagesordnung.pRedeListe as rede>
        \subsection*{Rede - ${rede.id}}
        \begin{itemize}
        \item Redner: ${rede.abgeordneter.vorname} ${rede.abgeordneter.name}
        \item Redner ID: ${rede.abgeordneter.id}
        <#if rede.abgeordneter.highestPriorityUrl != "notAvailable">
            \item Redner Bild URL: \href{${rede.abgeordneter.highestPriorityUrl}}{Link zum Bild}
            \item Redner Bild: \includegraphics[width=0.3\linewidth]{${rede.abgeordneter.filename}}
        <#else>
            \item Redner Bild URL: notAvailable
        </#if>
        \item TotalSentiment der NLP-Analyse: ${rede.sTotalSentiment!"notAvailable"}
        \item Text: ${rede.text}
        \end{itemize}
    </#list>
</#list>

\end{document}