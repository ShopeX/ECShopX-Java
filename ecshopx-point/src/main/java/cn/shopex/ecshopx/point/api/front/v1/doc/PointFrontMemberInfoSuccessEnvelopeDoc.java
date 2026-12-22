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

package cn.shopex.ecshopx.point.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 会员积分总数成功信封（标准 ApiResult，point front PointMemberController.info）。
 * 证据：PointMemberInfoService.info —— data 恒 4 键 {company_id,user_id,point,frozen_point}。
 * point 为可用积分 = 余额 − 冻结；余额来源优先级：开放平台积分启用 → 远程有效积分（null 回退本地余额）；否则数云 OEM → 数云余额；否则本地余额；
 * **达摩对接开且开放平台未启用** → 达摩当前积分覆盖（第三方异常时保留先前余额，不报错）。
 * frozen_point 取本地 point_member.frozen_point，无行或空值按 0。
 * 副作用：无 DB 写（可能第三方积分查询）。
 */
@Schema(name = "PointFrontMemberInfoSuccessEnvelope")
public class PointFrontMemberInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

		@Schema(description = "积分总数（恒 4 键）")
		public PointFrontMemberInfoDataDoc data;

		@Schema(name = "PointFrontMemberInfoData")
		public static class PointFrontMemberInfoDataDoc {

			@Schema(description = "公司 ID（claims 解析）", example = "38")
			public Long company_id;

			@Schema(description = "用户 ID（claims 解析）", example = "101")
			public Long user_id;

			@Schema(description = "可用积分，等于余额减冻结（开放平台/数云/达摩/本地余额按开关优先后再减本地冻结）", example = "1200")
			public Long point;

			@Schema(description = "冻结积分（本地 point_member.frozen_point）", example = "100")
			public Long frozen_point;
		}
}