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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；群发任务详情成功信封，对应运行时 {@code ApiResult.ok(Object)}
 * （{@code AliyunsmsTaskInfoService.getInfo}：命中本公司任务为 14 键；
 * id 缺失/非法/查无/跨公司时 data 为空数组 []）。
 */
@Schema(name = "AliyunsmsTaskInfoSuccessEnvelope")
public class AliyunsmsTaskInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "任务详情（命中 14 键；查无为 []，见 empty example）")
	public AliyunsmsTaskInfoDataDoc data;

	@Schema(name = "AliyunsmsTaskInfoData")
	public static class AliyunsmsTaskInfoDataDoc {

		@Schema(description = "任务 id", example = "1")
		public Long id;

		@Schema(description = "公司 id", example = "1")
		public Long company_id;

		@Schema(description = "任务名称", nullable = true, example = "会员日推广")
		public String task_name;

		@Schema(description = "目标会员 id 逗号串（建任务时的块内名单）", nullable = true, example = "5,6")
		public String user_id;

		@Schema(description = "签名 id", nullable = true, example = "1")
		public Integer sign_id;

		@Schema(description = "模板 id", nullable = true, example = "1")
		public Integer template_id;

		@Schema(description = "模板名称快照", nullable = true)
		public String template_name;

		@Schema(description = "号码数量（块内人数）", nullable = true, example = "2")
		public Integer total_num;

		@Schema(description = "失败号码数量", nullable = true, example = "0")
		public Integer failed_num;

		@Schema(description = "发送状态：1 等待中 / 2 发送成功 / 3 发送失败 / 4 已撤销", nullable = true, example = "1")
		public String status;

		@Schema(description = "发送时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer send_at;

		@Schema(description = "是否已发送", nullable = true, example = "0")
		public Integer is_send;

		@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", nullable = true)
		public Integer updated;
	}
}
