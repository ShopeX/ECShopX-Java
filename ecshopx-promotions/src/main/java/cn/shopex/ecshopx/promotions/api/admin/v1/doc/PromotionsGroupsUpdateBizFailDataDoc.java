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
 * 仅 OpenAPI 文档；更新拼团业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsGroupsUpdateBizFailData")
public class PromotionsGroupsUpdateBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化）：未查询到更新数据（groupId 空白/非数字/查无/begin或end null/UPDATE 0 行）/ 活动已开始，不可编辑（now≥end_time）/"
							+ " 活动名称必填, 且必须小于10 / 活动名称不能相同 / 限购数量0-999 / 成团人数2-999 / 请选择商品 / 请上传图片 / 分享描述必填 /"
							+ " 库存必填且≥0 / 销售价必填,且要大于0 / 成团时效1-99 / 活动时间必填 / 活动时间格式不正确 / 活动时长须大于成团时效 /"
							+ " 开始时间须大于当前 / 结束须大于开始 / 无效商品（进行中改 goods_id/SKU 集合变化、重复/非兄弟 SKU、跨货品）/ 商品不存在 / 赠品不可参与 /"
							+ " 拼团价不能高于销售价 / 拼团价不能高于店铺价,店铺ID：{id} / 参数 {key} 布尔值无效 /"
							+ " 跨活动冲突（硬编码中文）：相同时间内已经存在团购活动 / 相同时间内已经存在限时秒杀：{名称} / 相同时间内已经存在限时特惠：{名称} /"
							+ " 相同时间内已经存在助力砍价活动 / 相同时间内不能重复商品限购活动:{名称} / 相同时间内已经存在组合商品促销 / 相同时间内不能重复{类型}活动:{名称} /"
							+ " 在相同时段内，同一个商品只能参加一个活动",
			example = "活动已开始，不可编辑")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}