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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺入驻列表行（5 键）。
 * 证据：{@code HfpayEnterapplyMapper.selectEnterapplyApplyJoinList}（resultType=map）——
 * SELECT enterapply.hfpay_enterapply_id / enterapply.distributor_id / enterapply.status / distributor.name AS name
 * （LEFT JOIN distribution_distributor）；{@code HfpayEnterapplyReadService.getApplyList} 逐行规范化：
 * distributor_id/name 恒出现（NULL 列保留 null），附 status_msg=statusToMessage(status)
 * （1 未提交开户信息/2 审核中/3 审核成功/4 审核失败/其他 ""）。排序 hfpay_enterapply_id DESC。
 */
@Schema(name = "HfpayEnterapplyGetListRow", description = "店铺入驻列表行（JOIN 4 列 + status_msg）")
public class HfpayEnterapplyGetListRowDoc {

	@Schema(description = "入驻申请 ID（倒序排列键）", example = "1")
	public Long hfpay_enterapply_id;

	@Schema(description = "店铺 ID（恒出现；平台行为 null）", nullable = true)
	public Long distributor_id;

	@Schema(description = "状态（1 未提交进件信息/2 审核中/3 已开商户/4 审核失败；可 null）", example = "1", nullable = true)
	public String status;

	@Schema(description = "店铺名（distribution_distributor.name LEFT JOIN；恒出现，无店铺/未命中 null）", nullable = true)
	public String name;

	@Schema(description = "状态文案（1 未提交开户信息/2 审核中/3 审核成功/4 审核失败/其他 \"\"）", example = "未提交开户信息")
	public String status_msg;
}