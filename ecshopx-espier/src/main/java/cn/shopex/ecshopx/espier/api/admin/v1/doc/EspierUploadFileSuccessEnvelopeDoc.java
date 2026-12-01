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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；上传文件成功响应（**非标准 ApiResult**：controller 直接
 * {@code ResponseEntity.ok().body(Map.of("data", result))}，**无 code/msg 键**，UploadFileController.handleUploadFile）。
 * **data 双形态**（{@code UploadFileService.handleUploadFile}，@Transactional）：
 * 1) 同步形态（file_type ∈ purchase_goods/discount_goods/marketing_goods，handler.trySyncProcess →
 *    {@code EspierGoodsMarketingStyleSyncSupport.parseSync}）：{succ,invalid,fail}，不落上传记录；
 *    succ 元素 = Excel 模板列（purchase: item_bn/item_name/limit_num/limit_fee；discount: item_bn/item_name/limit_num；
 *    marketing: item_bn/item_name/activity_price/activity_store/limit_num/sort，见 EspierUploadHeaderCatalog）
 *    + 货号命中 DB 时的富化键（item_id/itemId/default_item_id/pics/market_price/item_name/itemName/item_type/nospec/sort/store/price）；
 *    fail 元素恒 {item_bn,item_name}（货号未命中）；invalid 恒 []。
 * 2) 异步/内联形态（其它 file_type）：上传记录行（UploadeFileRepository.getColumnNamesData + create）
 *    + file_type/operator_type/relation_id；handle_status 初始 "wait"、handle_line_num "0"、left_job_num 1、
 *    finish_time/finish_date/handle_message 初始 null；should_queue=true 提交后置异步任务，否则内联异步执行。
 * @Activated(routeAlias="espier.upload")。
 */
@Schema(name = "EspierUploadFileSuccessEnvelope")
public class EspierUploadFileSuccessEnvelopeDoc {

	@Schema(
			description = "上传结果（双形态：同步解析 {succ,invalid,fail} 或上传记录行；本端点无 code/msg 外层）",
			oneOf = {
				EspierUploadFileSyncResultDoc.class,
				EspierUploadFileRowDoc.class
			})
	public Object data;

	/** 同步形态：purchase_goods/discount_goods/marketing_goods 专用（parseSync）。 */
	@Schema(name = "EspierUploadFileSyncResult", description = "同步解析结果（purchase_goods/discount_goods/marketing_goods）")
	public static class EspierUploadFileSyncResultDoc {

		@ArraySchema(
				schema = @Schema(implementation = EspierUploadFileSyncSuccRowDoc.class),
				arraySchema = @Schema(description = "解析成功行（货号命中 DB；Excel 模板列 + 富化键）"))
		public List<EspierUploadFileSyncSuccRowDoc> succ;

		@Schema(description = "恒为空数组 []（代码固定 List.of()）", example = "[]")
		public List<Object> invalid;

		@ArraySchema(
				schema = @Schema(implementation = EspierUploadFileSyncFailRowDoc.class),
				arraySchema = @Schema(description = "解析失败行（货号未命中 DB，恒 2 键 item_bn/item_name）"))
		public List<EspierUploadFileSyncFailRowDoc> fail;
	}

	@Schema(name = "EspierUploadFileSyncSuccRow")
	public static class EspierUploadFileSyncSuccRowDoc {

		@Schema(description = "商品编码（Excel 模板列，必填非空白，否则 400「货号不能为空...请检查数据」；trim）", example = "BN001")
		public String item_bn;

		@Schema(description = "商品名称（Excel 模板列；货号命中 DB 时被 DB 名称覆盖）", example = "示例商品")
		public String item_name;

		@Schema(description = "每人限购/商品可兑换上限（Excel 模板列；purchase/discount/marketing）", example = "2")
		public Object limit_num;

		@Schema(description = "每人限额（Excel 模板列；仅 purchase_goods）", example = "100")
		public Object limit_fee;

		@Schema(description = "活动价（Excel 模板列；仅 marketing_goods）", example = "9.9")
		public Object activity_price;

		@Schema(description = "活动库存（Excel 模板列；仅 marketing_goods；非空时覆盖富化 store）", example = "100")
		public Object activity_store;

		@Schema(description = "排序（Excel 模板列 marketing；缺省补 0）", example = "0")
		public Object sort;

		@Schema(description = "商品 ID（富化键，字符串；货号命中 DB 时出现）", example = "1001")
		public String item_id;

		@Schema(description = "商品 ID 驼峰别名（富化键，同 item_id）", example = "1001")
		public String itemId;

		@Schema(description = "默认商品 ID（富化键，字符串；DB 缺失补 \"0\"）", example = "1001")
		public String default_item_id;

		@Schema(description = "商品图片（富化键，DB pics，缺省 []）")
		public List<Object> pics;

		@Schema(description = "市场价（富化键，字符串；DB 缺失补 \"0\"）", example = "1990")
		public String market_price;

		@Schema(description = "商品名称驼峰别名（富化键）", example = "示例商品")
		public String itemName;

		@Schema(description = "商品类型（富化键，DB 缺省 services）", example = "normal")
		public String item_type;

		@Schema(description = "是否无规格（富化键，固定 true）", example = "true")
		public Boolean nospec;

		@Schema(description = "库存（富化键；Excel activity_store 非空时取其值，否则 DB store）", example = "100")
		public Object store;

		@Schema(description = "价格（富化键；marketing/purchase 为活动价×100 的分数值，discount 取 DB price）", example = "990")
		public Object price;
	}

	@Schema(name = "EspierUploadFileSyncFailRow")
	public static class EspierUploadFileSyncFailRowDoc {

		@Schema(description = "商品编码（未命中 DB 的货号）", example = "BN404")
		public String item_bn;

		@Schema(description = "商品名称（Excel 值，缺省空串）", example = "未知商品")
		public String item_name;
	}

	/** 异步/内联形态：上传记录行（getColumnNamesData + create + service 追加键）。 */
	@Schema(name = "EspierUploadFileRow", description = "上传记录行（异步/内联处理形态）")
	public static class EspierUploadFileRowDoc {

		@Schema(description = "上传记录主键 ID（字符串化）", example = "1")
		public String id;

		@Schema(description = "公司 ID（字符串化）", example = "1")
		public String company_id;

		@Schema(description = "操作员 ID（字符串化，来自 JWT）", example = "1")
		public String operator_id;

		@Schema(description = "供应商 ID（operator_type=supplier 时为操作员 ID，否则 0）", example = "0")
		public Long supplier_id;

		@Schema(description = "原始文件名（空白缺省 upload.xlsx）", example = "goods.xlsx")
		public String file_name;

		@Schema(description = "上传文件类型（归一化后的 file_type）", example = "normal_goods")
		public String file_type;

		@Schema(description = "文件字节数（数字或字符串）", example = "10240")
		public Object file_size;

		@Schema(description = "文件大小格式化串（B/KB/MB，无空格，两位小数内）", example = "10KB")
		public String file_size_format;

		@Schema(description = "处理状态（创建时固定 wait；异步完成后 finish 等）", example = "wait")
		public String handle_status;

		@Schema(description = "已处理行数（创建时 \"0\"，数字或字符串）", example = "0")
		public Object handle_line_num;

		@Schema(description = "完成时间（Unix 秒；创建时 null）", nullable = true)
		public Long finish_time;

		@Schema(description = "完成时间格式化串（创建时 null）", nullable = true)
		public String finish_date;

		@Schema(description = "处理消息（JSON 解码值；创建时 null）", nullable = true)
		public Object handle_message;

		@Schema(description = "创建时间（Unix 秒）", example = "1764500000")
		public Integer created;

		@Schema(description = "创建时间格式化串", example = "2026-12-01 12:00:00")
		public String created_date;

		@Schema(description = "更新时间（Unix 秒）", example = "1764500000")
		public Integer updated;

		@Schema(description = "门店 ID（Activated 注入优先；employee_purchase 类型取 JWT distributor_id）", example = "0")
		public Long distributor_id;

		@Schema(description = "关联 ID（请求 relation_id，long）", example = "0")
		public Long relation_id;

		@Schema(description = "剩余任务数（创建时固定 1）", example = "1")
		public Integer left_job_num;

		@Schema(description = "商户 ID（字符串化；查 operators 表 merchant_id，缺省 \"0\"）", example = "0")
		public String merchant_id;

		@Schema(description = "操作员类型（来自 JWT，缺省空串）", example = "admin")
		public String operator_type;
	}
}