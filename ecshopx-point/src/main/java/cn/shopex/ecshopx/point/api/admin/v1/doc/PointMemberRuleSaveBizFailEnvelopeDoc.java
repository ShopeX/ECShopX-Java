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

package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；用户积分规则设置业务失败信封（HTTP 仍 200）：
 * **控制器局部 @ExceptionHandler(BadRequestException)**（PointMemberRuleController:99-113）直接构造
 * {@code {"data":{message,status_code:422}}}（嵌入码缺省 422；fieldErrors 非空时附 errors 键——本端点校验均无字段错误）。
 * message：积分名最长为8个字符 / 是否开启积分错误 / 是否开启积分抵扣错误 / 获取积分比例必填 / 获取积分限制必填 /
 * 获取积分时间点必填 / 每单积分抵扣金额上限最小为1 / 抵扣积分比例必填 / 是否包含运费错误 /
 * 每单积分抵扣金额上限为1-100的整数 / 参数类型错误（Redis 序列化失败）。
 */
@Schema(
		name = "PointMemberRuleSaveBizFailEnvelope",
		description = "业务校验失败（HTTP 200，data.status_code=422；控制器局部 Advice）")
public class PointMemberRuleSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointMemberRuleSaveBizFailDataDoc data;

	@Schema(name = "PointMemberRuleSaveBizFailData")
	public static class PointMemberRuleSaveBizFailDataDoc {

		@Schema(description =
				"错误文案：积分名最长为8个字符 / 是否开启积分错误 / 是否开启积分抵扣错误 / 获取积分比例必填 / 获取积分限制必填 /"
						+ " 获取积分时间点必填 / 每单积分抵扣金额上限最小为1 / 抵扣积分比例必填 / 是否包含运费错误 /"
						+ " 每单积分抵扣金额上限为1-100的整数 / 参数类型错误",
				example = "积分名最长为8个字符")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}