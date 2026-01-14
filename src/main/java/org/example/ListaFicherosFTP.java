package org.example;
import java.io.*;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPSClient;

public class ListaFicherosFTP {


    public static void main(String[] args) {

        if (args.length < 1) {
            System.out.println("ERROR: indicar como parámetros:");
            System.out.println("servidor usuario(opcional) contraseña(opcional)");
            System.exit(1);
        }
        String servidorFTP = args[0];

        String usuario = "anonymous", password = "";
        if (args.length >= 2) {
            usuario = args[1];
        }
        if (args.length >= 3) {
            password = args[2];
        }

        FTPClient clienteFTP = new FTPClient();

        try {
            clienteFTP.connect(servidorFTP);
            int codResp = clienteFTP.getReplyCode();
            if (!FTPReply.isPositiveCompletion(codResp)) {
                System.out.printf("ERROR: Conexión rechazada con código de respuesta %d.\n", codResp);
                System.exit(2);
            }

            clienteFTP.enterLocalPassiveMode();
            clienteFTP.setFileType(FTP.BINARY_FILE_TYPE);

            if (usuario != null && password != null) {
                boolean loginOK = clienteFTP.login(usuario, password);
                if (loginOK) {
                    System.out.printf("INFO: Login con usuario %s realizado.\n", usuario);
                }
                else {
                    System.out.printf("ERROR: Login con usuario %s rechazado.\n", usuario);
                    return;
                }
            }

            System.out.printf("INFO: Conexión establecida, mensaje de bienvenida del servidor:\n====\n%s\n====\n", clienteFTP.getReplyString());
            FTPFile[] fichero_servidor = clienteFTP.listFiles();
            leer_estructura(fichero_servidor,("Antes de Inserción-------------"));

            //  1. Crear carpeta "desdeJava"
                clienteFTP.makeDirectory("/desdeJava");

            //2.entrar en la carpeta
                clienteFTP.changeWorkingDirectory("/desdeJava");

            //3crear documento e introducir datos
            String textofichero="contenido de la línea insertada";
            InputStream escribir_datos = new ByteArrayInputStream(textofichero.getBytes());
            clienteFTP.storeFile("desdeElPrograma.txt",escribir_datos);
            escribir_datos.close();
            System.out.printf("\n\n");

            //leer archivo e imprimir contenido
            OutputStream leer_datos = new ByteArrayOutputStream();
            clienteFTP.retrieveFile("desdeElPrograma.txt",leer_datos);
            System.out.println(leer_datos.toString());

            leer_datos.close();
            clienteFTP.changeToParentDirectory();




            System.out.printf("INFO: Directorio actual en servidor: %s, contenidos:\n", clienteFTP.printWorkingDirectory());

            FTPFile[] fichServ = clienteFTP.listFiles();
            leer_estructura(fichServ,"Después de la  inserción -----------");



        } catch (IOException e) {
            System.out.println("ERROR: conectando al servidor");
            e.printStackTrace();
            return;
        } finally {
            if (clienteFTP != null) {
                try {
                    clienteFTP.disconnect();
                    System.out.println("INFO: conexión cerrada.");
                } catch (IOException e) {
                    System.out.println("AVISO: no se pudo cerrar la conexión.");
                }
            }
        }
    }

    private static void leer_estructura(FTPFile[] fichServ,String linea_recibida) {
        System.out.printf("INFO: Fila recibida: %s\n", linea_recibida);
        for(FTPFile f: fichServ) {
            String infoAdicFich = "";
            if(f.getType() == FTPFile.DIRECTORY_TYPE) {
                infoAdicFich = "/";
            }
            else if(f.getType() == FTPFile.SYMBOLIC_LINK_TYPE) {
                infoAdicFich = " -> " + f.getLink();
            }

            System.out.printf("%s%s\n", f.getName(), infoAdicFich);
        }
    }
}

