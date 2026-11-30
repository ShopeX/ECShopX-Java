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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；确认发货成功信封，对应
 * {@code ApiResult.ok(CommunityActivityService.toColumnNamesMap(updated))}
 * （community_activity 实体列名直映射 17 键；delivery_status 置 DONE、delivery_time 置当前秒）。
 */
@Schema(name = "CommunityActivityRowSuccessEnvelope")
public class CommunityActivityRowSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "活动对象（17 键，列名直映射）")
	public CommunityActivityRowDataDoc data;

	@Schema(name = "CommunityActivityRowData")
	public static class CommunityActivityRowDataDoc {

		@Schema(description = "活动 id", example = "1")
		public Long activity_id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "店铺 id（0 表示平台活动；nullable）", nullable = true, example = "0")
		public Integer distributor_id;

		@Schema(description = "团长 id", nullable = true, example = "5")
		public Long chief_id;

		@Schema(description = "活动名称", example = "示例社区团购活动")
		public String activity_name;

		@Schema(description = "活动图片", nullable = true)
		public String activity_pics;

		@Schema(description = "活动简介", nullable = true)
		public String activity_desc;

		@Schema(description = "活动详细介绍", nullable = true)
		public String activity_intro;

		@Schema(description = "开始时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer start_time;

		@Schema(description = "结束时间（Unix 秒）", nullable = true, example = "1700086400")
		public Integer end_time;

		@Schema(
				description = "活动状态：private 私有 / public 公开 / protected 隐藏 / success 确认成团 / fail 成团失败（缺省 public）",
				example = "success")
		public String activity_status;

		@Schema(description = "发货状态：PENDING 待发货 / DONE 已发货 / SUCCESS 已收货（本接口置 DONE）", example = "DONE")
		public String delivery_status;

		@Schema(description = "发货时间（Unix 秒；本接口置当前时间）", nullable = true, example = "1700086400")
		public Integer delivery_time;

		@Schema(description = "售后配置（ban 表示禁止售后；缺省 ban）", example = "ban")
		public String aftersales_setting;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created_at;

		@Schema(description = "更新时间（Unix 秒；本接口不更新该列）", nullable = true, example = "1700000000")
		public Integer updated_at;

		@Schema(description = "分享图片 URL", nullable = true)
		public String share_image_url;
	}
}