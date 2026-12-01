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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；导出 csv 文件（商品轮询导出）成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * ExportDataController:62）。data 恒 4 键 data/percent/total_count/file_name。
 * 证据：{@code ExportCsvDataService.exportCsvData}（:53-120）：Redis export_key:{key} 会话过滤 →
 * {@code ItemsExportCsvPollingPortImpl} → {@code GoodsItemsCsvExportService}（表头 buildTitleMapForPlatform:900-943，
 * 数据行 exportItemsPollingListRows:1239-1278 每页 200 条，按表头键顺序展开为字符串单元格；page=1 首行追加表头）。
 * percent：divisor≤0 → 100，否则 ceil(page*100*100/divisor) 上限 100；空页 → 100 并删 Redis 会话。
 * total_count：query total_count 为 null/空/"0" 时服务端实时 count（int），否则原样回显（string）。
 * file_name：{@code exportItemsPollingFileName}（:1169-1172）"items_yyyyMMdd_" + 随机 1000-9999。
 * 副作用：读 Redis 导出会话 + 只读 DB 查询；空页删 Redis 会话 key。
 * @Activated(routeAlias="espier.export.file.down")。
 */
@Schema(name = "EspierExportCsvSuccessEnvelope")
public class EspierExportCsvSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "导出数据（恒 4 键 data/percent/total_count/file_name）")
	public EspierExportCsvDataDoc data;

	@Schema(name = "EspierExportCsvData")
	public static class EspierExportCsvDataDoc {

		@Schema(
				description =
						"CSV 行数组（每行为字符串单元格数组，按表头键顺序；page=1 时首行为中文表头：管理分类/商品名称/SPU编码/SKU编码/简介/"
								+ "销售价/市场价/成本价/起订量/[各会员卡等级价]/[各VIP等级价]/库存/图片/详情图/规格图/视频/品牌/运费模板/分类/重量/条形码/单位/"
								+ "规格值/参数值/发货时间/是否支持分润/分润类型/拉新分润/推广分润/商品状态/所属供应商（等级列随公司配置动态增减）；"
								+ "本页无数据 → []（percent=100 并删除导出会话）；数据行中详情图/规格图固定空字符串）",
				example =
						"[[\"管理分类\",\"商品名称\",\"SPU编码\",\"SKU编码\",\"简介\",\"销售价\"],"
								+ "[\"默认分类\",\"测试商品\",\"SPU001\",\"SKU001\",\"简介\",\"99.00\"]]")
		public List<List<String>> data;

		@Schema(
				description = "导出进度百分比（0-100；ceil(page*100*100/total_count) 上限 100；总数 ≤0 或本页无数据 → 100）",
				example = "100")
		public Integer percent;

		@Schema(
				description = "总条数（query total_count 为 null/空/\"0\" 时为服务端实时 count 的整数；否则原样回显 query 字符串）",
				example = "200")
		public Object total_count;

		@Schema(
				description = "导出文件名（不含扩展名；items_yyyyMMdd_ + 随机 1000-9999）",
				example = "items_20261201_1234")
		public String file_name;
	}
}