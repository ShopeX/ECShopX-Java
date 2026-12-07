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

package cn.shopex.ecshopx.selfservice.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；参加活动**业务失败**信封（**HTTP 仍 200**，类级 {@code resource = DINGO}
 * → {@code {"data":{message,status_code:422}}}）。
 *
 * <p>可证文案（i18n messages_zh_CN.properties，按校验顺序）：
 * <ul>
 *   <li>**请指定报名活动** —— activity_id 合并后为 0</li>
 *   <li>**活动报名不允许修改** —— record_id &gt;0（本入口只支持新建）</li>
 *   <li>**活动太火爆了，请稍后再试** —— Redis 抢锁 joinActivity:{userId} 失败（3s 内重复提交），
 *       或记录编号生成重试耗尽</li>
 *   <li>**活动不存在** / **活动未开始或已结束** / **仅限特定会员参加** / **仅限特定店铺参加** /
 *       **活动名额已满，下次请早哦** / **不能重复报名** —— 活动有效性与配额校验</li>
 *   <li>**请填写报名表单** —— 活动配置了 temp_id（须走表单提交入口）</li>
 *   <li>**未查询到更新数据** —— 记录写入后回读为空</li>
 * </ul>
 *
 * <p>**「只有会员才可以参与报名」不会出现在响应中**：该分支抛 UnauthorizedException → 真实 401 固定英文文案。
 */
@Schema(
		name = "SelfserviceFrontJoinActivityBizFailEnvelope",
		description = "参加活动业务失败信封（HTTP 200，data.status_code=422）")
public class SelfserviceFrontJoinActivityBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SelfserviceFrontJoinActivityBizFailDataDoc data;

	@Schema(name = "SelfserviceFrontJoinActivityBizFailData")
	public static class SelfserviceFrontJoinActivityBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举的可达分支）", example = "请填写报名表单")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}