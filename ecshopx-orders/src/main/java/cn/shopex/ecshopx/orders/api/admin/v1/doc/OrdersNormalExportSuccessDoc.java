/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出实体订单成功响应（**裸 JSON，非 ApiResult 信封**：
 * {@code ResponseEntity<String>} 直写 {data:{filedir,filename,url}}，ExportDataController.exportOrderNormalData:598-605）。
 * **同步导出**（区别于其他导出端点的异步入队）：OrderNormalDataExportService.exportOrderNormalData:79-139 ——
 * COUNT=0 或 生成/上传失败 → data 恒 2 键 {filename:"",url:""}（**无 filedir，仍 200**）；
 * 成功 → ExportXlsxFileService.exportXlsx 3 键：filedir（export/xlsx/{yyyyMMddHHmmss+companyId}.xlsx 对象键）、
 * filename（同名 .xlsx）、url（**1 小时私有下载链接**）。
 * xlsx 10 列：订单号/订单标题/下单时间/手机号〔解密〕/订单价格〔元〕/订单状态〔中文〕/发货状态〔中文〕/商品名称/商品金额〔元〕/商品数量（每商品行一行）。
 * 副作用：SELECT normal 订单+商品行 + 手机号 lookup + xlsx 生成 + 文件存储上传；GET 不触发 @ShopLog。
 * @Activated(routeAlias="normal.list.export")。
 */
@Schema(name = "OrdersNormalExportSuccess")
public class OrdersNormalExportSuccessDoc {

	@Schema(description = "导出结果（成功 3 键；COUNT=0/失败恒 2 键空串形态）")
	public OrdersNormalExportDataDoc data;

	@Schema(name = "OrdersNormalExportData")
	public static class OrdersNormalExportDataDoc {

		@Schema(description = "存储对象键（条件键：仅成功时存在；COUNT=0/失败形态无此键）", example = "export/xlsx/202311011200001.xlsx")
		public String filedir;

		@Schema(description = "文件名（yyyyMMddHHmmss+companyId.xlsx；COUNT=0/失败 → 空串）", example = "202311011200001.xlsx")
		public String filename;

		@Schema(description = "私有下载链接（**有效期 3600 秒**；COUNT=0/失败 → 空串）", example = "https://cdn.example.com/export/xlsx/202311011200001.xlsx?sign=…")
		public String url;
	}
}