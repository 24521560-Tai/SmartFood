
package com.example.androidapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.androidapp.R;
import com.example.androidapp.model.ai.AiRecipeStepResponse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RecipeStepAdapter
        extends RecyclerView.Adapter<RecipeStepAdapter.StepViewHolder> {

    private final List<AiRecipeStepResponse> steps = new ArrayList<>();

    public RecipeStepAdapter(List<AiRecipeStepResponse> steps) {
        if (steps != null) {
            this.steps.addAll(steps);
        }

        // Sắp xếp các bước theo số thứ tự.
        this.steps.sort(Comparator.comparingInt(
                step -> step.stepNumber
        ));
    }

    @NonNull
    @Override
    public StepViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_step, parent, false);

        return new StepViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull StepViewHolder holder, int position) {

        AiRecipeStepResponse step = steps.get(position);

        holder.tvStepNumber.setText(String.valueOf(step.stepNumber));

        holder.tvStepInstruction.setText(
                step.instruction != null ? step.instruction : ""
        );
    }

    @Override
    public int getItemCount() {
        return steps.size();
    }

    static class StepViewHolder extends RecyclerView.ViewHolder {

        TextView tvStepNumber;
        TextView tvStepInstruction;

        public StepViewHolder(@NonNull View itemView) {
            super(itemView);

            tvStepNumber = itemView.findViewById(R.id.tvStepNumber);
            tvStepInstruction = itemView.findViewById(R.id.tvStepInstruction);
        }
    }
}
