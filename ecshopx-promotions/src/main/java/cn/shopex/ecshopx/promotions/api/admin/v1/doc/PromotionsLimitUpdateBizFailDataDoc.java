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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新限购业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsLimitUpdateBizFailData")
public class PromotionsLimitUpdateBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化）：未查询到更新数据（path limitId 空白/非数字/≤0、id+company 查无、UPDATE 0 行）/"
							+ " 请上传活动商品（shop 且 total_count+既有商品行=0）/ 活动名称必填 / 购买间隔天数格式不正确,请输入整数 / 限购数量格式错误 /"
							+ " 活动开始时间必填 / 活动结束时间必填 / is_long 参数类型不正确 / 请填写活动时间 / 活动时间格式不正确 /"
							+ " 活动生效时间必须大于当前时间（start≤now，**已开始活动不可改**）/ 活动时间必填 / 开始不能大于结束 / 无活动商品 /"
							+ " 存在赠品商品，请检查后再提交 / 请选择适用会员 / 请选择主类目 / 请选择标签 / 请选择品牌 / 商品已在限购{商品名} /"
							+ " 跨活动冲突（硬编码中文）：相同时间内已经存在团购活动 / 相同时间内已经存在限时秒杀：{名称} / 相同时间内已经存在助力砍价活动 /"
							+ " 相同时间内不能重复商品限购活动:{名称} / 其他未分类异常 → 原始异常 message（兜底）",
			example = "活动生效时间必须大于当前时间")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}