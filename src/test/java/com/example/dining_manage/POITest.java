package com.example.dining_manage;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;

public class POITest {
    public static void main(String[] args) throws Exception {
//        testAddPOI();
        testReadPOI();
    }

    //    写测试用例
    public static void testAddPOI() throws Exception {
        //    测试添加POI
        XSSFWorkbook excel = new XSSFWorkbook();//在内存中创建一个Excel文件
        //    创建一个sheet
        XSSFSheet sheet = excel.createSheet("sheet1");//在内存中创建一个sheet
        //    创建一个行
        XSSFRow row = sheet.createRow(0);//在sheet中创建一个行
        //    创建一个单元格
        XSSFCell cell = row.createCell(0);//在行中创建一个单元格
        //    设置单元格的值
        cell.setCellValue("First");
        XSSFCell cell2 = row.createCell(1);//在行中创建一个单元格
        cell2.setCellValue("Second");
        XSSFCell cell3 = row.createCell(2);//在行中创建一个单元格
        cell3.setCellValue("Third");

        //    保存Excel文件
        FileOutputStream fos = new FileOutputStream("D:/work-develop-app/java/Project/Web_AI_02/dining_manager/dining_manage/src/test/static/test.xlsx");
        excel.write(fos);
        fos.close();
        excel.close();
        System.out.println("添加POI成功");
    }
//    读测试用例
    public static void testReadPOI() throws Exception {
        //    测试读取POI
        XSSFWorkbook excel = new XSSFWorkbook("D:/work-develop-app/java/Project/Web_AI_02/dining_manager/dining_manage/src/test/static/test.xlsx");
        XSSFSheet sheet = excel.getSheetAt(0);
        int rowCount = sheet.getLastRowNum();
        System.out.println("行数：" + rowCount);

        for (int i = 0; i <= rowCount; i++) {
            XSSFRow row = sheet.getRow(i);
            String rowData = row.getCell(0).getStringCellValue();
            String rowData1 = row.getCell(1).getStringCellValue();
            String rowData2 = row.getCell(2).getStringCellValue();
            System.out.println("第" + (i + 1) + "行数据：" + rowData + " " + rowData1 + " " + rowData2);
        }

        excel.close();
    }
}

